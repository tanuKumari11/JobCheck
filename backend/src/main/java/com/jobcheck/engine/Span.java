package com.jobcheck.engine;

/** A piece of the message, so that the website can highlight it. End is not included. */
public record Span(int start, int end) {
}
