package com.jobcheck;

import com.jobcheck.report.StatsService;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;

import static org.junit.jupiter.api.Assertions.assertTrue;

/** Nothing listens on port 1, so every call to Redis fails. The app must still answer. */
@SpringBootTest(properties = {
        "spring.datasource.url=jdbc:h2:mem:redisdown;MODE=MySQL;DB_CLOSE_DELAY=-1",
        "spring.cache.type=redis",
        "spring.data.redis.url=redis://localhost:1"})
class RedisDownTest {

    @Autowired
    private StatsService stats;

    @Test
    void statisticsComeFromTheDatabase() {
        assertTrue(stats.stats().reports() > 0);
    }
}
