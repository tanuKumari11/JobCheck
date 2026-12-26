package com.jobcheck.report;

import jakarta.persistence.*;

/** "I got this too". The unique constraint gives each person one vote per report. */
@Entity
@Table(name = "report_votes", uniqueConstraints =
        @UniqueConstraint(name = "uk_vote_report_username", columnNames = {"report_id", "username"}))
public class ReportVote {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "report_id", nullable = false)
    private Long reportId;

    @Column(name = "username", nullable = false, length = 50)
    private String username;

    protected ReportVote() {
        // needed by JPA
    }

    public ReportVote(Long reportId, String username) {
        this.reportId = reportId;
        this.username = username;
    }
}
