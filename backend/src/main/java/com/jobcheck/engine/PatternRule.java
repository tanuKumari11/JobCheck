package com.jobcheck.engine;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.Comparator;
import java.util.List;
import java.util.Optional;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

/**
 * Looks for words with regular expressions.
 *
 * @param skipNegated ignore a match when the sentence says the opposite, such as "we never ask for a fee"
 */
public record PatternRule(SignalType type, boolean skipNegated, List<Pattern> patterns) implements Rule {

    /** Where one thought ends and the next one starts. */
    private static final Pattern CLAUSE_END =
            Pattern.compile("[!?;,\\n]|\\.\\s|\\b(?:but|however|lekin|and|aur|just|only|sirf)\\b", Pattern.CASE_INSENSITIVE);
    private static final Pattern NOT_BEFORE = Pattern.compile(
            "\\b(?:no|not|never|without|don't|doesn't|zero|free of|nahi|nahin|koi bhi|beware)\\b", Pattern.CASE_INSENSITIVE);
    private static final Pattern NOT_AFTER = Pattern.compile(
            "^[^.!?\\n]{0,30}\\b(?:nahi|nahin|not required|is not|are not|not needed)\\b", Pattern.CASE_INSENSITIVE);

    public static PatternRule find(SignalType type, String... patterns) {
        return new PatternRule(type, false, compile(patterns));
    }

    public static PatternRule findUnlessNegated(SignalType type, String... patterns) {
        return new PatternRule(type, true, compile(patterns));
    }

    private static List<Pattern> compile(String... patterns) {
        return Arrays.stream(patterns).map(p -> Pattern.compile(p, Pattern.CASE_INSENSITIVE)).toList();
    }

    @Override
    public Optional<Signal> check(String text) {
        List<Span> found = new ArrayList<>();
        for (Pattern pattern : patterns) {
            Matcher m = pattern.matcher(text);
            while (m.find()) {
                if (!(skipNegated && isNegated(text, m.start(), m.end()))) {
                    found.add(new Span(m.start(), m.end()));
                }
            }
        }
        return found.isEmpty() ? Optional.empty() : Optional.of(Signal.of(type, merge(found)));
    }

    static boolean isNegated(String text, int start, int end) {
        String before = text.substring(0, start);
        int clauseStart = 0;
        Matcher m = CLAUSE_END.matcher(before);
        while (m.find()) {
            clauseStart = m.end();
        }
        return NOT_BEFORE.matcher(before.substring(clauseStart)).find() || NOT_AFTER.matcher(text.substring(end)).find();
    }

    /** Two patterns may find overlapping words. The website needs each part of the text only once. */
    static List<Span> merge(List<Span> spans) {
        List<Span> sorted = spans.stream().sorted(Comparator.comparingInt(Span::start)).toList();
        List<Span> result = new ArrayList<>();
        for (Span s : sorted) {
            Span last = result.isEmpty() ? null : result.get(result.size() - 1);
            if (last != null && s.start() <= last.end()) {
                result.set(result.size() - 1, new Span(last.start(), Math.max(last.end(), s.end())));
            } else {
                result.add(s);
            }
        }
        return result;
    }
}
