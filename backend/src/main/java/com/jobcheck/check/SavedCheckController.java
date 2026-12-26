package com.jobcheck.check;

import com.jobcheck.check.CheckController.CheckRequest;
import com.jobcheck.common.ApiException;
import com.jobcheck.engine.CheckResult;
import com.jobcheck.engine.PrivacyMask;
import com.jobcheck.engine.RiskEngine;
import com.jobcheck.engine.RiskLevel;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

import java.time.Instant;
import java.util.List;

@RestController
@RequestMapping("/api/my/checks")
public class SavedCheckController {

    public record SavedView(Long id, String text, int score, RiskLevel level, Instant createdAt) {
        static SavedView of(SavedCheck c) {
            return new SavedView(c.getId(), c.getText(), c.getScore(), c.getLevel(), c.getCreatedAt());
        }
    }

    private final SavedCheckRepository checks;
    private final RiskEngine engine;

    public SavedCheckController(SavedCheckRepository checks, RiskEngine engine) {
        this.checks = checks;
        this.engine = engine;
    }

    @GetMapping
    public List<SavedView> list(Authentication user) {
        return checks.findTop50ByUsernameOrderByIdDesc(user.getName()).stream().map(SavedView::of).toList();
    }

    /** The score is worked out again here, because a score sent by the browser could be changed. */
    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public SavedView save(@Valid @RequestBody CheckRequest request, Authentication user) {
        CheckResult result = engine.check(request.text());
        String masked = PrivacyMask.mask(request.text());
        String text = masked.length() <= SavedCheck.MAX_TEXT ? masked : masked.substring(0, SavedCheck.MAX_TEXT);
        return SavedView.of(checks.save(
                new SavedCheck(user.getName(), text, result.score(), result.level(), Instant.now())));
    }

    @DeleteMapping("/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void delete(@PathVariable("id") Long id, Authentication user) {
        if (checks.deleteByIdAndUsername(id, user.getName()) == 0) {
            throw ApiException.notFound("Saved check");
        }
    }
}
