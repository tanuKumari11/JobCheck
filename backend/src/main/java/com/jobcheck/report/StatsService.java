package com.jobcheck.report;

import com.jobcheck.engine.SignalType;
import org.springframework.cache.annotation.Cacheable;
import org.springframework.stereotype.Service;

import java.io.Serializable;
import java.util.List;

/** Every visitor sees these numbers, but they change only when a moderator decides. So they are cached. */
@Service
public class StatsService {

    static final String CACHE = "stats";

    /** Serializable, because Redis stores these outside this app's memory. */
    public record Trick(SignalType trick, long total) implements Serializable {
    }

    public record Stats(long reports, List<Trick> tricks) implements Serializable {
    }

    private final ReportRepository reports;

    public StatsService(ReportRepository reports) {
        this.reports = reports;
    }

    /** The database is asked only the first time. DecisionListener clears the cache.
     *  It lives in this app's memory, or in Redis when CACHE_TYPE=redis, so that several servers can share it. */
    @Cacheable(CACHE)
    public Stats stats() {
        List<Trick> tricks = reports.countTricks(ReportStatus.APPROVED).stream()
                .map(t -> new Trick(t.getTrick(), t.getTotal())).toList();
        return new Stats(reports.countByStatus(ReportStatus.APPROVED), tricks);
    }
}
