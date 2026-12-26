package com.jobcheck.report;

import jakarta.persistence.*;

import java.time.Instant;

/** Who decided what, and when. Rows are only added, never changed. */
@Entity
@Table(name = "audit_logs")
public class AuditLog {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    /** Unique, so that one decision can never be written twice. */
    @Column(name = "report_id", nullable = false, unique = true)
    private Long reportId;

    @Column(name = "username", nullable = false, length = 50)
    private String username;

    @Column(nullable = false, length = 200)
    private String action;

    @Column(nullable = false)
    private Instant createdAt;

    protected AuditLog() {
        // needed by JPA
    }

    public AuditLog(Long reportId, String username, String action, Instant createdAt) {
        this.reportId = reportId;
        this.username = username;
        this.action = action;
        this.createdAt = createdAt;
    }

    public Long getId() {
        return id;
    }

    public String getUsername() {
        return username;
    }

    public String getAction() {
        return action;
    }

    public Instant getCreatedAt() {
        return createdAt;
    }
}
