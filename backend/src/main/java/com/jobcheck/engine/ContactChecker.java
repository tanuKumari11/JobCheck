package com.jobcheck.engine;

import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Optional;
import java.util.regex.Pattern;

/** Answers one question: does this email address or website belong to the company it claims to be? */
public class ContactChecker {

    public enum Verdict {
        OFFICIAL, JOB_BOARD, UNKNOWN, FREE_EMAIL, BAD_LINK, NOT_OFFICIAL
    }

    /** @param official the real domains of the company, empty when we do not know the company */
    public record ContactResult(Verdict verdict, String domain, List<String> official) {
    }

    private static final Pattern DOMAIN = Pattern.compile("[a-z0-9-]{1,63}(?:\\.[a-z0-9-]{1,63}){1,6}");
    /** Short names such as "tcs" or "ibm" are one letter away from too many real words. */
    private static final int MIN_NAME_FOR_TYPO = 5;

    /** @return empty when the contact is neither an email address nor a web address */
    public Optional<ContactResult> check(String company, String contact) {
        String domain = domainOf(contact);
        if (!DOMAIN.matcher(domain).matches()) {
            return Optional.empty();
        }
        List<String> official = officialDomains(company.toLowerCase(Locale.ROOT));
        return Optional.of(new ContactResult(verdict(domain, contact.contains("@"), official), domain, official));
    }

    private static Verdict verdict(String domain, boolean email, List<String> official) {
        if (Domains.belongsToAny(domain, official)) {
            return Verdict.OFFICIAL;
        }
        if (email && Domains.FREE_EMAIL.contains(domain)) {
            return Verdict.FREE_EMAIL;
        }
        if (!email && Domains.belongsToAny(domain, Domains.NEUTRAL)) {
            return Verdict.JOB_BOARD;
        }
        if (!official.isEmpty() || copiesKnownName(domain)) {
            return Verdict.NOT_OFFICIAL;
        }
        return ContactRules.isBadDomain(domain) ? Verdict.BAD_LINK : Verdict.UNKNOWN;
    }

    /** True for tcs-careers.com, wipro.jobs.in and lnfosys.com, but not for the companies' own domains. */
    private static boolean copiesKnownName(String domain) {
        for (Map.Entry<String, List<String>> brand : Domains.BRANDS.entrySet()) {
            if (Domains.belongsToAny(domain, brand.getValue())) {
                return false;
            }
        }
        for (String part : domain.split("[.-]")) {
            for (String name : Domains.BRANDS.keySet()) {
                boolean oneLetterOff = name.length() >= MIN_NAME_FOR_TYPO && Similarity.editDistance(part, name) == 1;
                if (part.equals(name) || oneLetterOff) {
                    return true;
                }
            }
        }
        return false;
    }

    private static List<String> officialDomains(String company) {
        return Domains.BRANDS.entrySet().stream()
                .filter(b -> Pattern.compile("\\b" + Pattern.quote(b.getKey()) + "\\b").matcher(company).find())
                .map(Map.Entry::getValue).findFirst().orElse(List.of());
    }

    /** hr@tcs.com, https://www.tcs.com/jobs and tcs.com all give tcs.com. */
    private static String domainOf(String contact) {
        String text = contact.trim().toLowerCase(Locale.ROOT);
        text = text.replaceFirst("^https?://", "").replaceFirst("[/?#:].*$", "");
        text = text.substring(text.lastIndexOf('@') + 1);
        return text.startsWith("www.") ? text.substring(4) : text;
    }
}
