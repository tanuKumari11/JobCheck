package com.jobcheck.report;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;

import java.time.Duration;
import java.time.Instant;
import java.util.List;

/** Reports that were never approved may hold private words, so they are not kept for long. */
@Component
public class ReportCleanup {

    static final Duration KEEP = Duration.ofDays(30);
    private static final Logger log = LoggerFactory.getLogger(ReportCleanup.class);

    private final ReportRepository reports;

    public ReportCleanup(ReportRepository reports) {
        this.reports = reports;
    }

    /** Runs one minute after the start and then every 6 hours. A fixed hour would be missed while a free server sleeps. */
    @Scheduled(initialDelay = 60_000, fixedDelay = 21_600_000)
    public void deleteOldReports() {
        long deleted = reports.deleteByStatusInAndExampleAndCreatedAtBefore(
                List.of(ReportStatus.PENDING, ReportStatus.REJECTED), false, Instant.now().minus(KEEP));
        if (deleted > 0) {
            log.info("Deleted {} old reports", deleted);
        }
    }
}
