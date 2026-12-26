package com.jobcheck.engine;

import java.util.List;
import java.util.Optional;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

/** A very high salary is suspicious only when the job asks for no experience. */
final class SalaryRule implements Rule {

    private static final Pattern BEGINNER = Pattern.compile(
            "\\bfreshers?\\b|\\bno experience\\b|\\b(?:10th|12th) pass\\b|\\bdata entry\\b|\\btyping\\b|\\bany qualification\\b",
            Pattern.CASE_INSENSITIVE);
    private static final Pattern PER_YEAR = Pattern.compile("(\\d{1,3})(?:\\.\\d+)?\\s*(?:lpa|lakhs? per annum)", Pattern.CASE_INSENSITIVE);
    private static final Pattern PER_MONTH = Pattern.compile(
            "([\\d,]{4,10})\\s*(?:/-)?\\s*(?:per month|/ ?month|monthly|a month|p\\.?m\\b)", Pattern.CASE_INSENSITIVE);
    private static final int HIGH_LPA = 18;
    private static final long HIGH_MONTHLY = 90_000;

    @Override
    public Optional<Signal> check(String text) {
        if (!BEGINNER.matcher(text).find()) {
            return Optional.empty();
        }
        Matcher year = PER_YEAR.matcher(text);
        while (year.find()) {
            if (Integer.parseInt(year.group(1)) >= HIGH_LPA) {
                return Optional.of(Signal.of(SignalType.BIG_SALARY, List.of(new Span(year.start(), year.end()))));
            }
        }
        Matcher month = PER_MONTH.matcher(text);
        while (month.find()) {
            String digits = month.group(1).replace(",", "");
            if (!digits.isEmpty() && Long.parseLong(digits) >= HIGH_MONTHLY) {
                return Optional.of(Signal.of(SignalType.BIG_SALARY, List.of(new Span(month.start(), month.end()))));
            }
        }
        return Optional.empty();
    }
}
