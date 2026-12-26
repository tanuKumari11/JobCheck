package com.jobcheck.engine;

import java.util.List;

/** @param score 0 to 100. It shows how many strong warning signs were found; it is not a probability. */
public record CheckResult(int score, RiskLevel level, List<Signal> warnings, List<Signal> goodSigns) {
}
