package com.jobcheck.report;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.transaction.annotation.Transactional;

import java.util.Collection;
import java.util.List;

public interface ReportVoteRepository extends JpaRepository<ReportVote, Long> {

    interface VoteCount {
        Long getReport();

        long getTotal();
    }

    long countByReportId(Long reportId);

    /** Counts the votes of a whole page with one query, instead of one query per report. */
    @Query("select v.reportId as report, count(v) as total from ReportVote v where v.reportId in :ids group by v.reportId")
    List<VoteCount> countFor(@Param("ids") Collection<Long> ids);

    @Modifying
    @Transactional
    @Query("delete from ReportVote v where v.reportId in (select r.id from ScamReport r where r.example = true)")
    void deleteVotesOfExamples();
}
