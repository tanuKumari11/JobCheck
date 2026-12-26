package com.jobcheck.report;

import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.stereotype.Component;

import java.time.Instant;

/** Writes one line in the audit log for each decision. */
@Component
public class AuditWriter {

    private final AuditLogRepository auditLogs;

    public AuditWriter(AuditLogRepository auditLogs) {
        this.auditLogs = auditLogs;
    }

    /**
     * Idempotent. Kafka may deliver the same message twice, for example when the app stops before it
     * confirms. A report is decided only once, so its ID is a unique key and the second save is refused.
     */
    public void write(ReportDecided event) {
        String action = (event.approved() ? "Approved" : "Rejected") + " report #" + event.reportId();
        try {
            auditLogs.saveAndFlush(new AuditLog(event.reportId(), event.moderator(), action, Instant.now()));
        } catch (DataIntegrityViolationException e) {
            // already written the first time
        }
    }
}
