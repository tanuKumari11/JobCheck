package com.jobcheck.engine;

import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Set;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

/** Finds email addresses and links in a message, and knows some real company domains. */
final class Domains {

    record Contact(String domain, boolean email, Span span) {
    }

    private static final Pattern EMAIL = Pattern.compile("[\\w.+-]{1,64}@([\\w-]{1,63}(?:\\.[\\w-]{2,63}){1,4})");
    private static final Pattern LINK = Pattern.compile(
            "(?:https?://|www\\.)([\\w-]{1,63}(?:\\.[\\w-]{1,63}){1,4})[^\\s]{0,200}"
                    + "|(?<![@\\w.-])((?:bit\\.ly|tinyurl\\.com|cutt\\.ly|t\\.ly|rb\\.gy|is\\.gd|t\\.me|wa\\.me|forms\\.gle)"
                    + "|(?:[\\w-]{1,63}\\.){1,4}(?:com|in|co\\.in|org|net|xyz|top|click|live|icu|buzz|shop|site|online))(?![\\w.-]*@)(?:/[^\\s]{0,200})?",
            Pattern.CASE_INSENSITIVE);

    static final Set<String> FREE_EMAIL = Set.of("gmail.com", "yahoo.com", "yahoo.co.in", "yahoo.in", "outlook.com",
            "hotmail.com", "rediffmail.com", "protonmail.com", "proton.me", "icloud.com");

    /** Job boards and tools that real recruiters also use, so they say nothing about the company. */
    static final Set<String> NEUTRAL = Set.of("linkedin.com", "naukri.com", "indeed.com", "instahyre.com",
            "internshala.com", "google.com", "forms.gle", "zoom.us", "microsoft.com", "youtube.com", "t.me", "wa.me");

    static final Map<String, List<String>> BRANDS = Map.ofEntries(
            Map.entry("tcs", List.of("tcs.com")),
            Map.entry("tata consultancy", List.of("tcs.com")),
            Map.entry("infosys", List.of("infosys.com")),
            Map.entry("wipro", List.of("wipro.com")),
            Map.entry("accenture", List.of("accenture.com")),
            Map.entry("cognizant", List.of("cognizant.com")),
            Map.entry("capgemini", List.of("capgemini.com")),
            Map.entry("deloitte", List.of("deloitte.com")),
            Map.entry("hcltech", List.of("hcltech.com", "hcl.com")),
            Map.entry("tech mahindra", List.of("techmahindra.com")),
            Map.entry("amazon", List.of("amazon.com", "amazon.in", "amazon.jobs")),
            Map.entry("flipkart", List.of("flipkart.com", "flipkartcareers.com")),
            Map.entry("ibm", List.of("ibm.com")));

    private Domains() {
    }

    static List<Contact> contactsIn(String text) {
        List<Contact> result = new ArrayList<>();
        Matcher email = EMAIL.matcher(text);
        while (email.find()) {
            result.add(new Contact(clean(email.group(1)), true, new Span(email.start(), email.end())));
        }
        Matcher link = LINK.matcher(text);
        while (link.find()) {
            boolean insideEmail = result.stream()
                    .anyMatch(c -> c.email() && link.start() < c.span().end() && link.end() > c.span().start());
            if (!insideEmail) {
                String domain = link.group(1) != null ? link.group(1) : link.group(2);
                result.add(new Contact(clean(domain), false, new Span(link.start(), link.end())));
            }
        }
        return result;
    }

    /** True for careers.tcs.com and tcs.com, but not for tcs.com.jobs.xyz or fake-tcs.com. */
    static boolean belongsTo(String domain, String owner) {
        return domain.equals(owner) || domain.endsWith("." + owner);
    }

    static boolean belongsToAny(String domain, Iterable<String> owners) {
        for (String owner : owners) {
            if (belongsTo(domain, owner)) {
                return true;
            }
        }
        return false;
    }

    private static String clean(String domain) {
        String lower = domain.toLowerCase(Locale.ROOT);
        return lower.startsWith("www.") ? lower.substring(4) : lower;
    }
}
