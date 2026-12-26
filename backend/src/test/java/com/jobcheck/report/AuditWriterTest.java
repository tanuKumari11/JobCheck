package com.jobcheck.report;

import org.junit.jupiter.api.Test;
import org.springframework.dao.DataIntegrityViolationException;

import static org.junit.jupiter.api.Assertions.assertDoesNotThrow;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

class AuditWriterTest {

    /** If this threw, Kafka would send the same message again and again. */
    @Test
    void sameMessageTwiceIsHarmless() {
        AuditLogRepository logs = mock(AuditLogRepository.class);
        when(logs.saveAndFlush(any())).thenReturn(null).thenThrow(new DataIntegrityViolationException("duplicate"));
        AuditWriter writer = new AuditWriter(logs);
        ReportDecided event = new ReportDecided(7L, true, "moderator");
        writer.write(event);
        assertDoesNotThrow(() -> writer.write(event));
        verify(logs, times(2)).saveAndFlush(any());
    }
}
