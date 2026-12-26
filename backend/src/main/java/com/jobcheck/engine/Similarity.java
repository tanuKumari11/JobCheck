package com.jobcheck.engine;

import java.util.HashSet;
import java.util.Locale;
import java.util.Set;

/**
 * Tells how alike two messages are. Scammers send the same text with a new name or number,
 * so comparing whole messages is not enough.
 */
public final class Similarity {

    private static final int GROUP = 3;

    private Similarity() {
    }

    /** Every group of three words in a row. "pay the fee today" gives "pay the fee" and "the fee today". */
    public static Set<String> wordGroups(String text) {
        String[] words = text.toLowerCase(Locale.ROOT).replaceAll("[^\\p{L}\\p{M}\\p{N}]+", " ").trim().split(" ");
        Set<String> groups = new HashSet<>();
        for (int i = 0; i + GROUP <= words.length; i++) {
            groups.add(words[i] + " " + words[i + 1] + " " + words[i + 2]);
        }
        return groups;
    }

    /** Jaccard similarity: shared groups divided by all groups. 0 is nothing in common, 100 is the same. */
    public static int percent(Set<String> a, Set<String> b) {
        if (a.isEmpty() || b.isEmpty()) {
            return 0;
        }
        Set<String> smaller = a.size() <= b.size() ? a : b;
        Set<String> larger = smaller == a ? b : a;
        long shared = smaller.stream().filter(larger::contains).count();
        return (int) (100 * shared / (a.size() + b.size() - shared));
    }

    /** Levenshtein distance: how many letters must be added, removed or changed to turn a into b. */
    static int editDistance(String a, String b) {
        int[] previous = new int[b.length() + 1];
        for (int j = 0; j <= b.length(); j++) {
            previous[j] = j;
        }
        for (int i = 1; i <= a.length(); i++) {
            int[] current = new int[b.length() + 1];
            current[0] = i;
            for (int j = 1; j <= b.length(); j++) {
                int replace = previous[j - 1] + (a.charAt(i - 1) == b.charAt(j - 1) ? 0 : 1);
                current[j] = Math.min(replace, Math.min(previous[j], current[j - 1]) + 1);
            }
            previous = current;
        }
        return previous[b.length()];
    }
}
