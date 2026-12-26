package com.jobcheck.engine;

import java.util.regex.Pattern;

/** Hides phone numbers, addresses and IDs before a message is saved or shown to other people. */
public final class PrivacyMask {

    /** Also covers UPI IDs such as name@okaxis. The part after @ stays, because it helps to spot fakes. */
    private static final Pattern BEFORE_AT = Pattern.compile("[\\w.+-]{1,64}@(?=[\\w-])");
    /** Eight or more digits, even with spaces or dashes between them: phones, Aadhaar, account numbers. */
    private static final Pattern LONG_NUMBER = Pattern.compile("\\+?\\d(?:[ -]?\\d){7,}");
    private static final Pattern PAN = Pattern.compile("\\b[A-Z]{5}\\d{4}[A-Z]\\b", Pattern.CASE_INSENSITIVE);
    private static final Pattern CHAT_LINK = Pattern.compile("\\b(t\\.me|wa\\.me)/\\S+", Pattern.CASE_INSENSITIVE);

    private PrivacyMask() {
    }

    public static String mask(String text) {
        String result = BEFORE_AT.matcher(text).replaceAll("[hidden]@");
        result = CHAT_LINK.matcher(result).replaceAll("$1/[hidden]");
        result = LONG_NUMBER.matcher(result).replaceAll("[number hidden]");
        return PAN.matcher(result).replaceAll("[ID hidden]");
    }
}
