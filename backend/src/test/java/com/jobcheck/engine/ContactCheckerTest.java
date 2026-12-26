package com.jobcheck.engine;

import com.jobcheck.engine.ContactChecker.Verdict;
import org.junit.jupiter.api.Test;

import static com.jobcheck.engine.ContactChecker.Verdict.*;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

class ContactCheckerTest {

    private final ContactChecker checker = new ContactChecker();

    @Test
    void acceptsTheRealDomain() {
        assertVerdict(OFFICIAL, "TCS", "hr@tcs.com");
        assertVerdict(OFFICIAL, "Tata Consultancy Services", "https://www.nextstep.tcs.com/campus?id=1");
    }

    @Test
    void findsCopiesOfKnownNames() {
        assertVerdict(NOT_OFFICIAL, "TCS", "hr@tcs-careers.com");
        assertVerdict(NOT_OFFICIAL, "TCS", "https://tcs.com.apply-now.xyz/form");
        assertVerdict(NOT_OFFICIAL, "TCS", "https://tcs.com@evil.example/login");
        assertVerdict(NOT_OFFICIAL, "", "careers@lnfosys.com");
    }

    @Test
    void separatesTheOtherCases() {
        assertVerdict(FREE_EMAIL, "Infosys", "infosys.hr@gmail.com");
        assertVerdict(JOB_BOARD, "Infosys", "www.linkedin.com/jobs/123");
        assertVerdict(BAD_LINK, "Bright Labs", "bit.ly/abc");
        assertVerdict(UNKNOWN, "Bright Labs", "jobs@brightlabs.io");
    }

    @Test
    void refusesTextThatIsNotAnAddress() {
        assertTrue(checker.check("TCS", "call me").isEmpty());
        assertTrue(checker.check("TCS", "9812345670").isEmpty());
    }

    private void assertVerdict(Verdict expected, String company, String contact) {
        assertEquals(expected, checker.check(company, contact).orElseThrow().verdict(), contact);
    }
}
