package com.jobcheck.engine;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class SimilarityTest {

    @Test
    void sameTextWithAnotherNameIsStillClose() {
        int percent = compare("Dear Tanu you are selected for the data entry job please pay the registration fee today",
                "Dear Rahul you are selected for the data entry job please pay the registration fee today");
        assertTrue(percent >= 70, "was " + percent);
    }

    @Test
    void differentAndVeryShortTextsAreNotAlike() {
        assertEquals(0, compare("Your interview is on Monday morning", "Please pay the registration fee today"));
        assertEquals(0, compare("hi", "hi"));
    }

    private static int compare(String a, String b) {
        return Similarity.percent(Similarity.wordGroups(a), Similarity.wordGroups(b));
    }
}
