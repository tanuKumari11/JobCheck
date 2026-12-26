package com.jobcheck.engine;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.Set;

/** Runs every rule on a message and adds the signs up. Plain Java, so tests need no Spring. */
public class RiskEngine {

    private static final String RUPEES = "(?:₹|\\brs\\.?|\\binr|\\brupees)";

    /** Rules for English, Hindi in English letters, and a mix of both. */
    static final List<PatternRule> PATTERN_RULES = List.of(
            PatternRule.findUnlessNegated(SignalType.ASKS_MONEY,
                    "\\b(?:registration|processing|training|security|joining|application|documentation|verification|onboarding|uniform|laptop|gate ?pass|kit|id card|medical)\\s+(?:fees?|charges?|deposit|amount|payment|cost)\\b",
                    "\\b(?:fully )?(?:refundable|one[- ]time)\\s+(?:security\\s+)?(?:fees?|deposit|amount|payment|charges?)\\b",
                    "\\b(?:please|kindly|must|need to|have to|has to|required to|just|only|first|then|to confirm)\\s+(?:pay|send|transfer|deposit)\\b[^.!?\\n]{0,40}(?:₹|rs\\.?|inr|\\d{3,})(?:[\\s,]{0,3}\\d){0,12}",
                    RUPEES + "\\s?[\\d,]{3,}\\s*(?:/-)?[^.!?\\n]{0,25}\\b(?:bhej\\w*|jama|deposit|refundable|dena hoga|dene honge|deni hogi|pay karo|pay kare\\w*)\\b",
                    "\\b(?:scan|pay|send|bhej\\w*)\\b[^.!?\\n]{0,30}\\b(?:qr code|upi id|gpay|google pay|phonepe|paytm)\\b"),
            PatternRule.findUnlessNegated(SignalType.ASKS_SECRET,
                    "\\b(?:otp|cvv|atm pin|upi pin|net ?banking|debit card number|credit card number)\\b"),
            PatternRule.find(SignalType.TASK_JOB,
                    "\\b(?:like|liking|subscrib\\w+|rate|rating|review(?:ing)?)\\b[^.!?\\n]{0,30}\\b(?:youtube|videos?|channels?|hotels?|products?|restaurants?|google maps)\\b",
                    "\\b(?:prepaid|merchant|vip|recharge)\\s+tasks?\\b",
                    "\\b(?:complete|per|each|simple|daily)\\s+(?:\\w+\\s+)?tasks?\\b[^.!?\\n]{0,40}(?:₹|\\brs\\.?|commission|earn)"),
            PatternRule.find(SignalType.NO_INTERVIEW,
                    "\\b(?:without|no|bina)\\s+(?:any\\s+|an\\s+|kisi\\s+)?interview\\b",
                    "\\binterview\\s+(?:nahi|nahin|not required|ki zaroorat nahi)\\b",
                    "\\b(?:direct|instant|spot)\\s+(?:joining|selection|hiring|offer)\\b"),
            PatternRule.find(SignalType.EASY_MONEY,
                    "\\b(?:earn|earning|income|salary|kama\\w*|pay)\\b[^.!?\\n]{0,30}\\d[\\d,]{2,}\\s*(?:/-)?\\s*(?:(?:-|to|se)\\s*(?:₹|rs\\.?)?\\s*[\\d,]{3,}\\s*(?:/-)?\\s*)?(?:per|a|/|har|every)?\\s*(?:day|hour|din|daily|roz)\\b",
                    "\\b(?:daily|roz(?:ana)?)\\s+(?:₹|rs\\.?)?\\s?(?:[\\d,]+\\s*)?(?:payment|payout|income|earning|kama\\w*)\\b",
                    "\\b(?:guaranteed|100%)\\s+(?:job|income|placement|joining)\\b",
                    "\\b(?:data entry|typing|copy[- ]paste|form filling|sms sending)\\s+(?:job|work)\\b"),
            PatternRule.find(SignalType.PRESSURE,
                    "\\b(?:only|last|sirf)\\s+\\d{1,3}\\s+(?:seats?|slots?|positions?|vacanc\\w+|openings?)\\b",
                    "\\bwithin\\s+(?:\\d{1,2}|one|two)\\s+(?:hours?|minutes?|mins?)\\b",
                    "\\b(?:immediately|today itself|aaj hi|abhi|turant)\\b",
                    "\\b(?:limited seats|hurry|last chance|offer will be cancel\\w+|jaldi)\\b"),
            PatternRule.find(SignalType.CHAT_ONLY,
                    "\\b(?:whats ?app|telegram)\\b", "\\b(?:t\\.me|wa\\.me)/\\S+"),
            PatternRule.findUnlessNegated(SignalType.ASKS_DOCUMENTS,
                    "\\b(?:aadhaa?r|pan card|passport copy|bank (?:account|details|passbook)|account number)\\b"),
            PatternRule.find(SignalType.HAS_INTERVIEW,
                    "\\b(?:technical|hr|first|second|final|coding|online|virtual|telephonic|video|aptitude|managerial)\\s+(?:interview|round|test|assessment)\\b",
                    "\\b(?:interview|assessment|test) (?:is scheduled|on|at|will be)\\b",
                    "\\b(?:invite you (?:for|to)|schedule) (?:an |the )?(?:\\w+ )?interview\\b"),
            PatternRule.find(SignalType.SAYS_NO_FEE,
                    "\\b(?:no|zero|never (?:ask|charge)[^.!?\\n]{0,30}|not (?:ask|charge|collect)[^.!?\\n]{0,30})\\s*(?:\\w+\\s+)?(?:fees?|charges?|money|payment)\\b"));

    /** Warnings that no good sign can make up for. */
    private static final Set<SignalType> SERIOUS =
            Set.of(SignalType.ASKS_MONEY, SignalType.ASKS_SECRET, SignalType.TASK_JOB, SignalType.WRONG_CONTACT);
    private static final double GOOD_SIGN_FACTOR = 0.75;

    private final List<Rule> rules;

    public RiskEngine() {
        rules = new ArrayList<>(PATTERN_RULES);
        rules.add(ContactRules::freeEmail);
        rules.add(ContactRules::badLink);
        rules.add(ContactRules::wrongContact);
        rules.add(ContactRules::companyEmail);
        rules.add(new SalaryRule());
    }

    public CheckResult check(String text) {
        List<Signal> found = new ArrayList<>();
        for (Rule rule : rules) {
            rule.check(text).ifPresent(found::add);
        }
        List<Signal> warnings = found.stream().filter(s -> s.type().isWarning())
                .sorted(Comparator.comparingDouble((Signal s) -> s.type().weight()).reversed()).toList();
        boolean serious = warnings.stream().anyMatch(s -> SERIOUS.contains(s.type()));
        // "No fee" next to a request for money is not a good sign, it is part of the trick
        List<Signal> goodSigns = found.stream().filter(s -> !s.type().isWarning())
                .filter(s -> !(serious && s.type() == SignalType.SAYS_NO_FEE)).toList();

        int score = score(warnings, serious ? 0 : goodSigns.size());
        return new CheckResult(score, RiskLevel.of(score), warnings, goodSigns);
    }

    /**
     * Each sign closes part of the distance that is left to 100, so many signs together
     * come close to 100 but never pass it. 0.75 and 0.30 give 1 - 0.25 x 0.70 = 0.825.
     */
    private static int score(List<Signal> warnings, int goodSigns) {
        double left = 1;
        for (Signal s : warnings) {
            left *= 1 - s.type().weight();
        }
        return (int) Math.round(100 * (1 - left) * Math.pow(GOOD_SIGN_FACTOR, goodSigns));
    }
}
