package com.jobcheck.report;

import org.springframework.cache.annotation.CacheEvict;
import org.springframework.stereotype.Component;
import org.springframework.transaction.event.TransactionPhase;
import org.springframework.transaction.event.TransactionalEventListener;

/** Runs only after the decision is saved for good. If the save fails, nothing here happens. */
@Component
public class DecisionListener {

    /** The numbers have changed, so the saved copy is thrown away and counted again at the next visit. */
    @CacheEvict(cacheNames = StatsService.CACHE, allEntries = true)
    @TransactionalEventListener(phase = TransactionPhase.AFTER_COMMIT)
    public void clearStats(ReportDecided event) {
        // the annotation does the work
    }
}
