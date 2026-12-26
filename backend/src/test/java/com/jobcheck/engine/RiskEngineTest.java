package com.jobcheck.engine;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import java.io.IOException;
import java.io.InputStream;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

class RiskEngineTest {

    private final RiskEngine engine = new RiskEngine();

    @Test
    void highRiskWhenMoneyIsAskedWithoutInterview() {
        CheckResult r = engine.check("You are selected without interview. Please pay Rs 1,500 registration fee.");
        assertEquals(RiskLevel.HIGH, r.level());
        assertEquals(List.of(SignalType.ASKS_MONEY, SignalType.NO_INTERVIEW), types(r.warnings()));
    }

    @Test
    void evidencePointsToTheExactWords() {
        String text = "Hello. The registration fee is small.";
        Span span = engine.check(text).warnings().get(0).evidence().get(0);
        assertEquals("registration fee", text.substring(span.start(), span.end()));
    }

    @Test
    void understandsWhenAFeeIsDenied() {
        assertFalse(types(engine.check("We never ask for a registration fee.").warnings()).contains(SignalType.ASKS_MONEY));
        assertFalse(types(engine.check("Registration fee nahi lagega.").warnings()).contains(SignalType.ASKS_MONEY));
        assertTrue(types(engine.check("There is no interview, just pay Rs 500 now.").warnings()).contains(SignalType.ASKS_MONEY));
        assertTrue(types(engine.check("No joining fee but refundable deposit is needed.").warnings()).contains(SignalType.ASKS_MONEY));
    }

    @Test
    void readsHindiInEnglishLetters() {
        CheckResult r = engine.check("Bina interview ke job. Rs 999 jama karo, abhi.");
        assertEquals(List.of(SignalType.ASKS_MONEY, SignalType.NO_INTERVIEW, SignalType.PRESSURE), types(r.warnings()));
    }

    @Test
    void comparesCompanyNameWithItsRealDomain() {
        assertTrue(hasWrongContact("TCS is hiring. Write to tcs.jobs@gmail.com"));
        assertTrue(hasWrongContact("Apply on www.infosys-hiring.com"));
        assertTrue(hasWrongContact("Apply on https://tcs.com.apply-now.xyz/form"), "the real name in front must not fool it");
        assertTrue(hasWrongContact("Wipro hiring. Apply at wipro-careers.example-jobs.xyz today"));
        assertFalse(hasWrongContact("TCS is hiring. Register on nextstep.tcs.com today"));
        assertFalse(hasWrongContact("TCS is hiring. See https://nextstep.tcs.com/"));
        assertFalse(hasWrongContact("TCS opening posted on www.linkedin.com/jobs/123"));
        assertFalse(hasWrongContact("I worked at TCS before."));
    }

    @Test
    void highSalaryMattersOnlyForBeginners() {
        assertTrue(types(engine.check("Freshers needed, 25 LPA").warnings()).contains(SignalType.BIG_SALARY));
        assertFalse(types(engine.check("Architect, 12 years experience, 40 LPA").warnings()).contains(SignalType.BIG_SALARY));
        assertFalse(types(engine.check("Freshers needed, 4.5 LPA").warnings()).contains(SignalType.BIG_SALARY));
    }

    @Test
    void goodSignsLowerTheScoreButNeverHideASeriousWarning() {
        int alone = engine.check("Write to abc@gmail.com").score();
        int withInterview = engine.check("Write to abc@gmail.com for the technical interview").score();
        assertTrue(withInterview < alone);
        assertEquals(engine.check("Pay the registration fee").score(),
                engine.check("Pay the registration fee after the technical interview").score());
    }

    @Test
    void longStrangeTextIsStillFast() {
        String text = "pay ".repeat(2_500) + "1".repeat(5_000) + "a@".repeat(1_000);
        assertTimeoutPreemptively(java.time.Duration.ofSeconds(2), () -> engine.check(text));
    }

    /**
     * These messages were written by hand for this project. They are not real messages, so the
     * result shows that the rules do what they should, not how accurate they are in real life.
     */
    @Test
    @DisplayName("Sorts the example messages into scam and real")
    void sortsExampleMessages() throws IOException {
        int scams = 0, caught = 0, real = 0, falseAlarms = 0;
        List<String> mistakes = new ArrayList<>();
        for (String line : examples()) {
            String[] parts = line.split("\t", 2);
            boolean flagged = engine.check(parts[1]).level() != RiskLevel.LOW;
            boolean scam = parts[0].equals("SCAM");
            if (scam) {
                scams++;
                caught += flagged ? 1 : 0;
            } else {
                real++;
                falseAlarms += flagged ? 1 : 0;
            }
            if (scam != flagged) {
                mistakes.add(line);
            }
        }
        System.out.printf("EXAMPLES: caught %d of %d scams, %d false alarms in %d real messages%n",
                caught, scams, falseAlarms, real);
        mistakes.forEach(m -> System.out.println("  mistake: " + m));
        assertTrue(caught >= scams * 0.9, "too many scams missed");
        assertTrue(falseAlarms <= real * 0.12, "too many false alarms");
    }

    private static List<String> examples() throws IOException {
        try (InputStream in = RiskEngineTest.class.getResourceAsStream("/messages.tsv")) {
            return new String(in.readAllBytes(), StandardCharsets.UTF_8).lines().filter(l -> !l.isBlank()).toList();
        }
    }

    private boolean hasWrongContact(String text) {
        return types(engine.check(text).warnings()).contains(SignalType.WRONG_CONTACT);
    }

    private static List<SignalType> types(List<Signal> signals) {
        return signals.stream().map(Signal::type).toList();
    }
}
