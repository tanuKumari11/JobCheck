package com.jobcheck.check;

import com.jobcheck.engine.RiskLevel;
import jakarta.persistence.*;
import org.hibernate.annotations.JdbcTypeCode;
import org.hibernate.type.SqlTypes;

import java.time.Instant;

/** A check that a user chose to keep. */
@Entity
@Table(name = "saved_checks", indexes = @Index(name = "idx_saved_username", columnList = "username"))
public class SavedCheck {

    static final int MAX_TEXT = 1_000;

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "username", nullable = false, length = 50)
    private String username;

    @Column(nullable = false, length = MAX_TEXT)
    private String text;

    @Column(nullable = false)
    private int score;

    @Column(name = "risk_level", nullable = false, length = 10)
    @Enumerated(EnumType.STRING)
    @JdbcTypeCode(SqlTypes.VARCHAR)
    private RiskLevel level;

    @Column(nullable = false)
    private Instant createdAt;

    protected SavedCheck() {
        // needed by JPA
    }

    public SavedCheck(String username, String text, int score, RiskLevel level, Instant createdAt) {
        this.username = username;
        this.text = text;
        this.score = score;
        this.level = level;
        this.createdAt = createdAt;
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

    public RiskLevel getLevel() {
        return level;
    }

    public Instant getCreatedAt() {
        return createdAt;
    }
}
