package com.jobcheck.engine;

import java.util.List;

/** One thing noticed in a message, with a reason and the words that caused it. */
public record Signal(SignalType type, String title, String reason, List<Span> evidence) {

    public static Signal of(SignalType type, List<Span> evidence) {
        return new Signal(type, type.title(), type.reason(), List.copyOf(evidence));
    }
}
