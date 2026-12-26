package com.jobcheck.report;

import com.jobcheck.common.ApiException;
import com.jobcheck.engine.CheckResult;
import com.jobcheck.engine.PrivacyMask;
import com.jobcheck.engine.RiskEngine;
import com.jobcheck.engine.Signal;
import com.jobcheck.engine.SignalType;
import com.jobcheck.engine.Similarity;
import com.jobcheck.report.ReportVoteRepository.VoteCount;
import org.springframework.context.ApplicationEventPublisher;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.time.Duration;
import java.time.Instant;
import java.util.HexFormat;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Optional;
import java.util.Set;
import java.util.stream.Collectors;

@Service
public class ReportService {

    public record ReportView(Long id, String text, int score, Set<SignalType> signals, boolean example,
                             Instant createdAt, long votes) {
        static ReportView of(ScamReport r, long votes) {
            return new ReportView(r.getId(), r.getText(), r.getScore(), Set.copyOf(r.getSignals()), 
                    r.isExample(), r.getCreatedAt(), votes);
        }
    }

    public record ReportPage(List<ReportView> reports, int page, int totalPages) {
    }

    public record SimilarReport(Long id, int percent, boolean example) {
    }

    private static final int PAGE_SIZE = 9;
    private static final int REPORTS_PER_DAY = 10;
    private static final int SIMILAR_FROM_PERCENT = 40;

    private final ReportRepository reports;
    private final ReportVoteRepository votes;
    private final RiskEngine engine;
    private final ApplicationEventPublisher events;

    public ReportService(ReportRepository reports, ReportVoteRepository votes, RiskEngine engine,
                         ApplicationEventPublisher events) {
        this.reports = reports;
        this.votes = votes;
        this.engine = engine;
        this.events = events;
    }

    /** Not @Transactional: a broken unique constraint must be caught here, after the save has been rolled back. */
    public void submit(String text, String username) {
        Instant yesterday = Instant.now().minus(Duration.ofDays(1));
        if (reports.countBySubmittedByAndCreatedAtAfter(username, yesterday) >= REPORTS_PER_DAY) {
            throw new ApiException(HttpStatus.TOO_MANY_REQUESTS, "You can send 10 reports a day. Please try again tomorrow.");
        }
        try {
            reports.saveAndFlush(create(text, username, false));
        } catch (DataIntegrityViolationException e) {
            throw new ApiException(HttpStatus.CONFLICT, "This message has already been reported. Thank you!");
        }
    }

    /** The signs are read from the full text, because hiding an email address would also hide who it belongs to. */
    ScamReport create(String text, String username, boolean example) {
        CheckResult result = engine.check(text);
        String masked = PrivacyMask.mask(text);
        if (masked.length() > ScamReport.MAX_TEXT) {
            masked = masked.substring(0, ScamReport.MAX_TEXT);
        }
        Set<SignalType> signals = result.warnings().stream().map(Signal::type).collect(Collectors.toSet());
        return new ScamReport(masked, hash(masked), result.score(), signals, example, username, Instant.now());
    }

    // The signals are loaded from their own table when they are first read, so the transaction must still be open.
    @Transactional(readOnly = true)
    public ReportPage approved(String search, SignalType trick, int page) {
        PageRequest request = PageRequest.of(Math.max(page, 0), PAGE_SIZE);
        String words = likePattern(search);
        Page<ScamReport> found = trick == null
                ? reports.search(ReportStatus.APPROVED, words, request)
                : reports.searchTrick(ReportStatus.APPROVED, trick, words, request);

        List<Long> ids = found.getContent().stream().map(ScamReport::getId).toList();
        Map<Long, Long> totals = ids.isEmpty() ? Map.of()
                : votes.countFor(ids).stream().collect(Collectors.toMap(VoteCount::getReport, VoteCount::getTotal));
        return new ReportPage(found.getContent().stream()
                .map(r -> ReportView.of(r, totals.getOrDefault(r.getId(), 0L))).toList(),
                found.getNumber(), found.getTotalPages());
    }

    /** In SQL, % and _ mean "anything". A visitor who types them wants the real letters, so they are escaped. */
    static String likePattern(String search) {
        String escaped = search.trim().toLowerCase(Locale.ROOT)
                .replace("!", "!!").replace("%", "!%").replace("_", "!_");
        return "%" + escaped + "%";
    }

    /** @return the new number of votes */
    public long vote(Long id, String username) {
        reports.findById(id).filter(r -> r.getStatus() == ReportStatus.APPROVED)
                .orElseThrow(() -> ApiException.notFound("Report"));
        try {
            votes.saveAndFlush(new ReportVote(id, username));
        } catch (DataIntegrityViolationException e) {
            throw new ApiException(HttpStatus.CONFLICT, "You have already been counted.");
        }
        return votes.countByReportId(id);
    }

    @Transactional(readOnly = true)
    public List<ReportView> waiting(boolean example) {
        return reports.findTop50ByStatusAndExampleOrderByIdAsc(ReportStatus.PENDING, example)
                .stream().map(r -> ReportView.of(r, 0)).toList();
    }

    /** @param onlyExamples true for demo moderators, who must never publish what a real person sent */
    @Transactional
    public void decide(Long id, boolean approve, String moderator, boolean onlyExamples) {
        ScamReport report = reports.findById(id)
                .filter(r -> r.isExample() == onlyExamples)
                .orElseThrow(() -> ApiException.notFound("Report"));
        if (report.getStatus() != ReportStatus.PENDING) {
            throw new ApiException(HttpStatus.CONFLICT, "Someone has already decided on this report.");
        }
        report.decide(approve, moderator);
        events.publishEvent(new ReportDecided(id, approve, moderator));
    }

    /** Compares with the 300 newest reports, which is fast enough to do on every check. */
    public Optional<SimilarReport> findSimilar(String text) {
        Set<String> words = Similarity.wordGroups(PrivacyMask.mask(text));
        SimilarReport best = null;
        for (ScamReport r : reports.findTop300ByStatusOrderByIdDesc(ReportStatus.APPROVED)) {
            int percent = Similarity.percent(words, Similarity.wordGroups(r.getText()));
            if (percent >= SIMILAR_FROM_PERCENT && (best == null || percent > best.percent())) {
                best = new SimilarReport(r.getId(), percent, r.isExample());
            }
        }
        return Optional.ofNullable(best);
    }

    /** Capital letters and spaces do not make a message new. */
    static String hash(String text) {
        String normal = text.toLowerCase(Locale.ROOT).replaceAll("\\s+", " ").trim();
        try {
            return HexFormat.of().formatHex(
                    MessageDigest.getInstance("SHA-256").digest(normal.getBytes(StandardCharsets.UTF_8)));
        } catch (NoSuchAlgorithmException e) {
            throw new IllegalStateException("Every Java version has SHA-256", e);
        }
    }
}
