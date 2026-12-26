package com.jobcheck.engine;

import com.jobcheck.engine.Domains.Contact;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.function.Predicate;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

/** Rules about who is writing: the email address and the links. */
final class ContactRules {

    private static final Pattern BAD_DOMAIN = Pattern.compile(
            "^(?:bit\\.ly|tinyurl\\.com|cutt\\.ly|t\\.ly|rb\\.gy|is\\.gd)$|\\.(?:xyz|top|click|live|icu|buzz|shop)$|^[\\d.]+$");

    private ContactRules() {
    }

    static boolean isBadDomain(String domain) {
        return BAD_DOMAIN.matcher(domain).find();
    }

    static Optional<Signal> freeEmail(String text) {
        return signal(SignalType.FREE_EMAIL, text, c -> c.email() && Domains.FREE_EMAIL.contains(c.domain()));
    }

    static Optional<Signal> badLink(String text) {
        return signal(SignalType.BAD_LINK, text, c -> isBadDomain(c.domain()));
    }

    static Optional<Signal> companyEmail(String text) {
        if (wrongContact(text).isPresent()) {
            return Optional.empty();
        }
        return signal(SignalType.COMPANY_EMAIL, text, c -> c.email() && !Domains.FREE_EMAIL.contains(c.domain())
                && !isBadDomain(c.domain()));
    }

    /** "TCS is hiring, write to tcs.hr@gmail.com": the message names TCS, but no contact belongs to TCS. */
    static Optional<Signal> wrongContact(String text) {
        List<Contact> contacts = Domains.contactsIn(text).stream()
                .filter(c -> !Domains.belongsToAny(c.domain(), Domains.NEUTRAL)).toList();
        if (contacts.isEmpty()) {
            return Optional.empty();
        }
        for (Map.Entry<String, List<String>> brand : Domains.BRANDS.entrySet()) {
            Optional<Span> name = nameOutsideContacts(brand.getKey(), text, contacts);
            boolean inDomain = contacts.stream().anyMatch(c -> c.domain().contains(brand.getKey()));
            boolean official = contacts.stream().anyMatch(c -> Domains.belongsToAny(c.domain(), brand.getValue()));
            if ((name.isPresent() || inDomain) && !official) {
                List<Span> evidence = new ArrayList<>(contacts.stream().map(Contact::span).toList());
                name.ifPresent(evidence::add);
                return Optional.of(Signal.of(SignalType.WRONG_CONTACT, PatternRule.merge(evidence)));
            }
        }
        return Optional.empty();
    }

    private static Optional<Span> nameOutsideContacts(String name, String text, List<Contact> contacts) {
        Matcher m = Pattern.compile("\\b" + Pattern.quote(name) + "\\b", Pattern.CASE_INSENSITIVE).matcher(text);
        while (m.find()) {
            int start = m.start();
            if (contacts.stream().noneMatch(c -> start >= c.span().start() && start < c.span().end())) {
                return Optional.of(new Span(m.start(), m.end()));
            }
        }
        return Optional.empty();
    }

    private static Optional<Signal> signal(SignalType type, String text, Predicate<Contact> matches) {
        List<Span> found = Domains.contactsIn(text).stream().filter(matches).map(Contact::span).toList();
        return found.isEmpty() ? Optional.empty() : Optional.of(Signal.of(type, found));
    }
}
