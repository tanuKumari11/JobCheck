package com.jobcheck.report;

import org.springframework.boot.ApplicationArguments;
import org.springframework.boot.ApplicationRunner;
import org.springframework.stereotype.Component;

import java.util.ArrayList;
import java.util.List;

/** Puts made-up reports in the app at every start, so that visitors have something to see and moderate. */
@Component
public class ExampleReports implements ApplicationRunner {

    static final List<String> APPROVED = List.of(
            "Congratulations! Your resume is shortlisted for work from home. Salary 35,000 per month. Pay Rs 1,499 registration fee to confirm your seat. WhatsApp 9000000001.",
            "Part time job! Like YouTube videos and earn Rs 3000 to 8000 per day. No experience needed. Join Telegram t.me/example",
            "You are selected in TCS without interview. Kindly deposit Rs. 2,500 as refundable security amount. Mail your documents to example.hr@gmail.com",
            "Airport job vacancy for ground staff, 12th pass, salary 95,000 per month. Uniform charges Rs 1,850 refundable. Call now, limited seats.",
            "Ghar baithe kamao 2000 roz. Data entry job, koi interview nahi. Sirf 5 seats bachi hain. WhatsApp karo 9000000002",
            "Your laptop will be sent by courier. Please pay laptop deposit of 4500 within 2 hours otherwise offer will be cancelled.");

    static final List<String> WAITING = List.of(
            "Final step: share the OTP you received so that we can verify your bank account for salary credit.",
            "Wipro hiring freshers 22 LPA. Apply at wipro-careers.example-jobs.xyz today itself. No interview.",
            "Hi, thank you for applying. We would like to invite you for a technical interview on Monday at 11 AM. There is no fee.");

    private final ReportRepository reports;
    private final ReportVoteRepository votes;
    private final ReportService service;

    public ExampleReports(ReportRepository reports, ReportVoteRepository votes, ReportService service) {
        this.reports = reports;
        this.votes = votes;
        this.service = service;
    }

    @Override
    public void run(ApplicationArguments args) {
        votes.deleteVotesOfExamples();
        reports.deleteByExample(true); // starts fresh, so demo moderators always find work
        List<ScamReport> examples = new ArrayList<>();
        for (String text : APPROVED) {
            ScamReport report = service.create(text, "example", true);
            report.decide(true, "example");
            examples.add(report);
        }
        WAITING.forEach(text -> examples.add(service.create(text, "example", true)));
        reports.saveAll(examples);
    }
}
