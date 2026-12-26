package com.jobcheck.report;

import org.junit.jupiter.api.Test;
import org.mockito.ArgumentCaptor;

import java.time.Duration;
import java.time.Instant;

import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.ArgumentMatchers.anyCollection;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verify;

class ReportCleanupTest {

    @Test
    void deletesOnlyRealReportsOlderThanThirtyDays() {
        ReportRepository reports = mock(ReportRepository.class);
        new ReportCleanup(reports).deleteOldReports();

        ArgumentCaptor<Instant> time = ArgumentCaptor.forClass(Instant.class);
        verify(reports).deleteByStatusInAndExampleAndCreatedAtBefore(anyCollection(), eq(false), time.capture());
        Duration age = Duration.between(time.getValue(), Instant.now());
        assertTrue(age.compareTo(Duration.ofDays(30)) >= 0 && age.compareTo(Duration.ofDays(31)) < 0);
    }
}
