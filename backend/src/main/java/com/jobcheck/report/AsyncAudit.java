package com.jobcheck.report;

import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.scheduling.annotation.Async;
import org.springframework.stereotype.Component;
import org.springframework.transaction.event.TransactionPhase;
import org.springframework.transaction.event.TransactionalEventListener;

/** Used when Kafka is off, as on the free server: writes the audit log on another thread of this app. */
@Component
@ConditionalOnProperty(name = "app.kafka-enabled", havingValue = "false", matchIfMissing = true)
public class AsyncAudit {

    private final AuditWriter writer;

    public AsyncAudit(AuditWriter writer) {
        this.writer = writer;
    }

    @Async
    @TransactionalEventListener(phase = TransactionPhase.AFTER_COMMIT)
    public void onDecision(ReportDecided event) {
        writer.write(event);
    }
}
