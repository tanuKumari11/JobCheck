package com.jobcheck.report;

import com.jobcheck.common.ApiException;
import com.jobcheck.engine.RiskEngine;
import com.jobcheck.engine.SignalType;
import org.junit.jupiter.api.Test;
import org.springframework.context.ApplicationEventPublisher;
import org.springframework.dao.DataIntegrityViolationException;

import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.*;

/** Uses Mockito, so no database is needed. */
class ReportServiceTest {

    private static final String MESSAGE = "You are selected. Pay the registration fee of Rs 999 to riya@gmail.com or call 9812345670.";

    private final ReportRepository reports = mock(ReportRepository.class);
    private final ReportVoteRepository votes = mock(ReportVoteRepository.class);
    private final ApplicationEventPublisher events = mock(ApplicationEventPublisher.class);
    private final ReportService service = new ReportService(reports, votes, new RiskEngine(), events);

    @Test
    void hidesPersonalDetailsButKeepsTheSigns() {
        ScamReport report = service.create(MESSAGE, "tanu", false);
        assertFalse(report.getText().contains("riya"));
        assertFalse(report.getText().contains("9812345670"));
        assertTrue(report.getSignals().containsAll(List.of(SignalType.ASKS_MONEY, SignalType.FREE_EMAIL)));
        assertEquals(ReportStatus.PENDING, report.getStatus());
    }

    @Test
    void sameMessageIsNotReportedTwice() {
        when(reports.saveAndFlush(any())).thenThrow(new DataIntegrityViolationException("duplicate"));
        assertStatus(409, () -> service.submit(MESSAGE, "tanu"));
        assertEquals(ReportService.hash("Pay  Now"), ReportService.hash("pay now"));
    }

    @Test
    void stopsAfterTenReportsADay() {
        when(reports.countBySubmittedByAndCreatedAtAfter(anyString(), any())).thenReturn(10L);
        assertStatus(429, () -> service.submit(MESSAGE, "tanu"));
        verify(reports, never()).saveAndFlush(any());
    }

    @Test
    void demoModeratorCannotTouchRealReports() {
        ScamReport real = service.create(MESSAGE, "tanu", false);
        when(reports.findById(1L)).thenReturn(Optional.of(real));
        assertStatus(404, () -> service.decide(1L, true, "demo", true));
        assertEquals(ReportStatus.PENDING, real.getStatus());
    }

    @Test
    void aReportIsDecidedOnlyOnce() {
        ScamReport real = service.create(MESSAGE, "tanu", false);
        when(reports.findById(1L)).thenReturn(Optional.of(real));
        service.decide(1L, true, "moderator", false);
        assertEquals(ReportStatus.APPROVED, real.getStatus());
        verify(events).publishEvent(new ReportDecided(1L, true, "moderator"));
        assertStatus(409, () -> service.decide(1L, false, "moderator", false));
    }

    @Test
    void findsTheSameTrickWithAnotherNumber() {
        when(reports.findTop300ByStatusOrderByIdDesc(ReportStatus.APPROVED))
                .thenReturn(List.of(service.create(MESSAGE, "tanu", false)));
        assertTrue(service.findSimilar(MESSAGE.replace("9812345670", "9000000000")).orElseThrow().percent() > 90);
        assertTrue(service.findSimilar("Your technical interview is on Monday at our Noida office.").isEmpty());
    }

    @Test
    void eachPersonIsCountedOnce() {
        ScamReport approved = service.create(MESSAGE, "tanu", false);
        when(reports.findById(1L)).thenReturn(Optional.of(approved));
        assertStatus(404, () -> service.vote(1L, "asha")); // still waiting for a moderator
        approved.decide(true, "moderator");
        when(votes.saveAndFlush(any())).thenThrow(new DataIntegrityViolationException("duplicate"));
        assertStatus(409, () -> service.vote(1L, "asha"));
    }

    @Test
    void searchTreatsPercentAsANormalLetter() {
        assertEquals("%100!% job%", ReportService.likePattern(" 100% Job "));
        assertEquals("%%", ReportService.likePattern(""));
    }

    private static void assertStatus(int status, org.junit.jupiter.api.function.Executable action) {
        assertEquals(status, assertThrows(ApiException.class, action).getStatus().value());
    }
}
