package com.jobcheck.engine;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;

class PrivacyMaskTest {

    @Test
    void hidesPersonalDetailsButKeepsTheUsefulPart() {
        assertEquals("Call [number hidden] or mail [hidden]@gmail.com", PrivacyMask.mask("Call +91 98123 45670 or mail riya.hr@gmail.com"));
        assertEquals("Pay to [hidden]@okaxis", PrivacyMask.mask("Pay to riya123@okaxis"));
        assertEquals("PAN [ID hidden], Aadhaar [number hidden]", PrivacyMask.mask("PAN ABCDE1234F, Aadhaar 1234 5678 9012"));
        assertEquals("Join t.me/[hidden]", PrivacyMask.mask("Join t.me/easyearn24"));
    }

    @Test
    void keepsAmountsAndYears() {
        assertEquals("Pay Rs 1,499 for batch 2026", PrivacyMask.mask("Pay Rs 1,499 for batch 2026"));
    }
}
