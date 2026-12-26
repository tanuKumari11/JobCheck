package com.jobcheck.engine;

public enum RiskLevel {
    LOW,
    MEDIUM,
    HIGH;

    static RiskLevel of(int score) {
        return score >= 60 ? HIGH : score >= 30 ? MEDIUM : LOW;
    }
}
