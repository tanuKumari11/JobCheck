package com.jobcheck.report;

import com.jobcheck.engine.SignalType;
import jakarta.persistence.*;
import org.hibernate.annotations.BatchSize;
import org.hibernate.annotations.JdbcTypeCode;
import org.hibernate.type.SqlTypes;

import java.time.Instant;
import java.util.HashSet;
import java.util.Set;

/** A suspicious message that someone sent in. The text is saved only after phone numbers and names of accounts are hidden. */
@Entity
@Table(name = "scam_reports", indexes = @Index(name = "idx_report_status", columnList = "status"))
public class ScamReport {

    public static final int MAX_TEXT = 3_000;

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false, length = MAX_TEXT)
    private String text;

    /** SHA-256 of the text. Unique, so the same message cannot be reported twice. */
    @Column(nullable = false, unique = true, length = 64)
    private String textHash;

    @Column(nullable = false)
    private int score;

    /** Kept in its own table, so the database can count which trick is most common. */
    @ElementCollection
    @CollectionTable(name = "report_signals", joinColumns = @JoinColumn(name = "report_id"))
    @Column(name = "signal_type", nullable = false, length = 30)
    @Enumerated(EnumType.STRING)
    @JdbcTypeCode(SqlTypes.VARCHAR)
    @BatchSize(size = 50)
    private Set<SignalType> signals = new HashSet<>();

    @Column(name = "status", nullable = false, length = 20)
    @Enumerated(EnumType.STRING)
    @JdbcTypeCode(SqlTypes.VARCHAR)
    private ReportStatus status = ReportStatus.PENDING;

    /** Made up by us to show how the app works. The website always says so. */
    @Column(nullable = false)
    private boolean example;

    @Column(nullable = false, length = 50)
    private String submittedBy;

    @Column(length = 50)
    private String reviewedBy;

    @Column(nullable = false)
    private Instant createdAt;

    /** Optimistic locking: if two moderators decide at once, the second save fails. */
    @Version
    private long version;

    protected ScamReport() {
        // needed by JPA
    }

    public ScamReport(String text, String textHash, int score, Set<SignalType> signals, boolean example,
                      String submittedBy, Instant createdAt) {
        this.text = text;
        this.textHash = textHash;
        this.score = score;
        this.signals = new HashSet<>(signals);
        this.example = example;
        this.submittedBy = submittedBy;
        this.createdAt = createdAt;
    }

    public void decide(boolean approve, String moderator) {
        this.status = approve ? ReportStatus.APPROVED : ReportStatus.REJECTED;
        this.reviewedBy = moderator;
    }

    public Long getId() {
        return id;
    }

    public String getText() {
        return text;
    }

    public int getScore() {
        return score;
    }

    public Set<SignalType> getSignals() {
        return signals;
    }

    public ReportStatus getStatus() {
        return status;
    }

    public boolean isExample() {
        return example;
    }

    public Instant getCreatedAt() {
        return createdAt;
    }
}
