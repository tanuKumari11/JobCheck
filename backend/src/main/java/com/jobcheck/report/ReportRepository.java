package com.jobcheck.report;

import com.jobcheck.engine.SignalType;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.transaction.annotation.Transactional;

import java.time.Instant;
import java.util.Collection;
import java.util.List;

public interface ReportRepository extends JpaRepository<ScamReport, Long> {

    /** One row of the "most common tricks" chart. */
    interface TrickCount {
        SignalType getTrick();

        long getTotal();
    }

    /** @param words the search text between two % signs; use "%" to find everything */
    @Query("select r from ScamReport r where r.status = :status and lower(r.text) like :words escape '!' order by r.id desc")
    Page<ScamReport> search(@Param("status") ReportStatus status, @Param("words") String words, Pageable pageable);

    @Query("select r from ScamReport r join r.signals s where r.status = :status and s = :trick "
            + "and lower(r.text) like :words escape '!' order by r.id desc")
    Page<ScamReport> searchTrick(@Param("status") ReportStatus status, @Param("trick") SignalType trick,
                                 @Param("words") String words, Pageable pageable);

    List<ScamReport> findTop50ByStatusAndExampleOrderByIdAsc(ReportStatus status, boolean example);

    List<ScamReport> findTop300ByStatusOrderByIdDesc(ReportStatus status);

    long countByStatus(ReportStatus status);

    long countBySubmittedByAndCreatedAtAfter(String submittedBy, Instant time);

    @Query("select s as trick, count(r) as total from ScamReport r join r.signals s "
            + "where r.status = :status group by s order by count(r) desc")
    List<TrickCount> countTricks(@Param("status") ReportStatus status);

    @Transactional
    long deleteByStatusInAndExampleAndCreatedAtBefore(Collection<ReportStatus> statuses, boolean example, Instant time);

    @Transactional
    void deleteByExample(boolean example);
}
