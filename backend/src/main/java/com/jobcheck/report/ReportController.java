package com.jobcheck.report;

import com.jobcheck.engine.SignalType;
import com.jobcheck.report.ReportService.ReportPage;
import com.jobcheck.report.ReportService.ReportView;
import com.jobcheck.report.StatsService.Stats;
import jakarta.validation.Valid;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import org.springframework.http.HttpStatus;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

import java.time.Instant;
import java.util.List;

@RestController
@RequestMapping("/api")
public class ReportController {

    public record NewReport(@NotNull @Size(min = 30, max = 3000) String text) {
    }

    public record Decision(@NotNull Boolean approve) {
    }

    public record Votes(long votes) {
    }

    public record LogView(Long id, String username, String action, Instant createdAt) {
    }

    private final ReportService service;
    private final StatsService statsService;
    private final AuditLogRepository auditLogs;

    public ReportController(ReportService service, StatsService statsService, AuditLogRepository auditLogs) {
        this.service = service;
        this.statsService = statsService;
        this.auditLogs = auditLogs;
    }

    @GetMapping("/reports")
    public ReportPage approved(@RequestParam(name = "search", defaultValue = "") String search,
                               @RequestParam(name = "trick", required = false) SignalType trick,
                               @RequestParam(name = "page", defaultValue = "0") int page) {
        return service.approved(search, trick, page);
    }

    /** The report stays hidden until a moderator approves it. */
    @PostMapping("/reports")
    @ResponseStatus(HttpStatus.CREATED)
    public void submit(@Valid @RequestBody NewReport request, Authentication user) {
        service.submit(request.text(), user.getName());
    }

    /** "I got this too" */
    @PostMapping("/reports/{id}/votes")
    public Votes vote(@PathVariable("id") Long id, Authentication user) {
        return new Votes(service.vote(id, user.getName()));
    }

    @GetMapping("/stats")
    public Stats stats() {
        return statsService.stats();
    }

    @GetMapping("/moderation/reports")
    public List<ReportView> waiting(Authentication user) {
        return service.waiting(isDemo(user));
    }

    /** Demo moderators see only what demo moderators did. */
    @GetMapping("/moderation/log")
    public List<LogView> auditLog(Authentication user) {
        List<AuditLog> logs = isDemo(user)
                ? auditLogs.findTop20ByUsernameOrderByIdDesc(user.getName())
                : auditLogs.findTop20ByOrderByIdDesc();
        return logs.stream().map(l -> new LogView(l.getId(), l.getUsername(), l.getAction(), l.getCreatedAt())).toList();
    }

    @PatchMapping("/moderation/reports/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void decide(@PathVariable("id") Long id, @Valid @RequestBody Decision decision, Authentication user) {
        service.decide(id, decision.approve(), user.getName(), isDemo(user));
    }

    private static boolean isDemo(Authentication user) {
        return user.getAuthorities().stream().anyMatch(a -> a.getAuthority().equals("ROLE_DEMO_MODERATOR"));
    }
}
