package com.jobcheck.report;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.kafka.annotation.KafkaListener;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.stereotype.Component;
import org.springframework.transaction.event.TransactionPhase;
import org.springframework.transaction.event.TransactionalEventListener;

/**
 * Used when KAFKA_ENABLED=true. A decision becomes a Kafka message, so it is not lost if this app stops,
 * and another service, for example one that sends emails, could read the same topic later.
 */
@Component
@ConditionalOnProperty(name = "app.kafka-enabled", havingValue = "true")
public class KafkaAudit {

    static final String TOPIC = "report-decisions";

    private final KafkaTemplate<String, String> kafka;
    private final ObjectMapper json;
    private final AuditWriter writer;

    public KafkaAudit(KafkaTemplate<String, String> kafka, ObjectMapper json, AuditWriter writer) {
        this.kafka = kafka;
        this.json = json;
        this.writer = writer;
    }

    /** Producer. The report ID is the key, so messages about one report stay in order. */
    @TransactionalEventListener(phase = TransactionPhase.AFTER_COMMIT)
    public void send(ReportDecided event) throws JsonProcessingException {
        kafka.send(TOPIC, String.valueOf(event.reportId()), json.writeValueAsString(event));
    }

    /** Consumer. */
    @KafkaListener(topics = TOPIC, groupId = "jobcheck-audit")
    public void receive(String message) throws JsonProcessingException {
        writer.write(json.readValue(message, ReportDecided.class));
    }
}
