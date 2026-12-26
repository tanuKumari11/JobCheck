package com.jobcheck.check;

import com.jobcheck.common.ApiException;
import com.jobcheck.engine.CheckResult;
import com.jobcheck.engine.ContactChecker;
import com.jobcheck.engine.ContactChecker.ContactResult;
import com.jobcheck.engine.RiskEngine;
import com.jobcheck.report.ReportService;
import com.jobcheck.report.ReportService.SimilarReport;
import jakarta.validation.Valid;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;

/** Works without login. The message is checked and forgotten. */
@RestController
@RequestMapping("/api/checks")
public class CheckController {

    static final int MIN_TEXT = 30;
    static final int MAX_TEXT = 10_000;

    public record CheckRequest(@NotNull @Size(min = MIN_TEXT, max = MAX_TEXT) String text) {
    }

    /** @param similar null when nothing alike has been reported */
    public record CheckResponse(String text, CheckResult result, SimilarReport similar) {
    }

    public record ContactRequest(@NotNull @Size(max = 100) String company, @NotNull @Size(min = 4, max = 300) String contact) {
    }

    private final RiskEngine engine;
    private final ContactChecker contactChecker;
    private final ReportService reports;
    private final PdfText pdfText;

    public CheckController(RiskEngine engine, ContactChecker contactChecker, ReportService reports, PdfText pdfText) {
        this.engine = engine;
        this.contactChecker = contactChecker;
        this.reports = reports;
        this.pdfText = pdfText;
    }

    @PostMapping
    public CheckResponse checkText(@Valid @RequestBody CheckRequest request) {
        return check(request.text());
    }

    @PostMapping("/pdf")
    public CheckResponse checkPdf(@RequestParam("file") MultipartFile file) throws IOException {
        String text = pdfText.read(file.getBytes());
        if (text.length() < MIN_TEXT) {
            throw new ApiException(HttpStatus.BAD_REQUEST,
                    "No text was found. The PDF is probably a photo; please type or paste the message instead.");
        }
        return check(text.length() > MAX_TEXT ? text.substring(0, MAX_TEXT) : text);
    }

    @PostMapping("/contact")
    public ContactResult checkContact(@Valid @RequestBody ContactRequest request) {
        return contactChecker.check(request.company(), request.contact())
                .orElseThrow(() -> new ApiException(HttpStatus.BAD_REQUEST,
                        "Type an email like hr@company.com or a website like company.com."));
    }

    private CheckResponse check(String text) {
        return new CheckResponse(text, engine.check(text), reports.findSimilar(text).orElse(null));
    }
}
