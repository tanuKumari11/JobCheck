package com.jobcheck;

import com.jobcheck.report.AuditLogRepository;
import com.jobcheck.report.ReportService;
import com.jobcheck.report.StatsService;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.testcontainers.service.connection.ServiceConnection;
import org.springframework.data.redis.core.StringRedisTemplate;
import org.testcontainers.containers.GenericContainer;
import org.testcontainers.containers.MySQLContainer;
import org.testcontainers.junit.jupiter.Container;
import org.testcontainers.junit.jupiter.Testcontainers;
import org.testcontainers.kafka.KafkaContainer;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

/** Runs against real MySQL, Redis and Kafka in Docker. It is skipped on a computer without Docker. */
@SpringBootTest(properties = {"spring.cache.type=redis", "app.kafka-enabled=true"})
@Testcontainers(disabledWithoutDocker = true)
class RealServicesTest {

    @Container
    @ServiceConnection
    static final MySQLContainer<?> MYSQL = new MySQLContainer<>("mysql:8.4");

    @Container
    @ServiceConnection(name = "redis")
    static final GenericContainer<?> REDIS = new GenericContainer<>("redis:7-alpine").withExposedPorts(6379);

    @Container
    @ServiceConnection
    static final KafkaContainer KAFKA = new KafkaContainer("apache/kafka:3.9.1");

    @Autowired
    private ReportService reports;
    @Autowired
    private StatsService stats;
    @Autowired
    private AuditLogRepository auditLogs;
    @Autowired
    private StringRedisTemplate redis;

    @Test
    void decisionClearsRedisAndTravelsThroughKafka() throws Exception {
        long before = stats.stats().reports();
        assertEquals(before, stats.stats().reports(), "read back from Redis");
        assertFalse(redis.keys("stats*").isEmpty(), "the statistics are stored in Redis");

        Long id = reports.waiting(true).get(0).id();
        reports.decide(id, true, "tester", true);
        assertEquals(before + 1, stats.stats().reports(), "the old number was cleared");

        assertTrue(auditLogArrives(), "the message came back from Kafka");
        assertEquals(1, reports.approved("otp", null, 0).reports().size(), "search works on MySQL");
    }

    private boolean auditLogArrives() throws InterruptedException {
        for (int i = 0; i < 150; i++) {
            if (!auditLogs.findTop20ByUsernameOrderByIdDesc("tester").isEmpty()) {
                return true;
            }
            Thread.sleep(200);
        }
        return false;
    }
}
