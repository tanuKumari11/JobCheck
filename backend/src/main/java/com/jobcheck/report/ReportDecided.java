package com.jobcheck.report;

/** Published when a moderator decides. Other classes react to it, and ReportService does not need to know them. */
public record ReportDecided(Long reportId, boolean approved, String moderator) {
}
