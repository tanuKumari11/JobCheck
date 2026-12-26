package com.jobcheck.engine;

/**
 * Everything the engine can notice.
 * The weight is how strongly the sign alone points to a scam: 0 is not at all, 1 is certain.
 * These weights are a judgement, not measured from data.
 */
public enum SignalType {
    ASKS_MONEY(0.75, "Asks you to pay", "Real employers do not take money from you to give you a job."),
    ASKS_SECRET(0.80, "Asks for an OTP, PIN or card", "Anyone with these can empty your account. No recruiter needs them."),
    TASK_JOB(0.70, "Paid for likes, reviews or tasks", "Task jobs pay small amounts first, then ask you to put in your own money."),
    WRONG_CONTACT(0.50, "Company name and contact do not match", "It names a well-known company, but the email or link does not belong to that company."),
    NO_INTERVIEW(0.45, "Selected without an interview", "Companies talk to people before hiring them."),
    BAD_LINK(0.45, "Link hides where it goes", "Short links and unusual web addresses are often used to hide fake sites."),
    EASY_MONEY(0.45, "Easy money promised", "High daily income for simple work is a common trap."),
    FREE_EMAIL(0.35, "Uses a free email address", "Most companies write from their own domain, not Gmail or Yahoo."),
    BIG_SALARY(0.35, "Salary is too high for the role", "It offers far more than freshers are normally paid."),
    PRESSURE(0.30, "Hurries you", "Pressure stops you from checking whether the offer is real."),
    CHAT_ONLY(0.25, "Moves the talk to WhatsApp or Telegram", "Chat accounts are easy to fake and easy to delete."),
    ASKS_DOCUMENTS(0.20, "Asks for ID or bank details", "Share these only after you have confirmed the company and accepted a written offer."),

    COMPANY_EMAIL("Writes from a company email", "The address uses a company domain. Check that the domain is really theirs."),
    HAS_INTERVIEW("Has a test or interview", "The message describes a normal hiring process."),
    SAYS_NO_FEE("Says there is no fee", "It says you do not have to pay. Walk away if this changes later.");

    private final double weight;
    private final String title;
    private final String reason;

    SignalType(double weight, String title, String reason) {
        this.weight = weight;
        this.title = title;
        this.reason = reason;
    }

    /** A good sign has no weight. */
    SignalType(String title, String reason) {
        this(0, title, reason);
    }

    public double weight() {
        return weight;
    }

    public String title() {
        return title;
    }

    public String reason() {
        return reason;
    }

    public boolean isWarning() {
        return weight > 0;
    }
}
