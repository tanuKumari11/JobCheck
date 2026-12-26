package com.jobcheck.security;

import com.jobcheck.common.ApiException;
import jakarta.validation.Valid;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.http.HttpStatus;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.Locale;

@RestController
@RequestMapping("/api/auth")
public class AuthController {

    // BCrypt reads at most 72 bytes, so longer passwords are not accepted
    public record RegisterRequest(
            @NotNull @Pattern(regexp = "[A-Za-z0-9_]{3,30}", message = "must be 3 to 30 letters, digits or _") String username,
            @NotNull @Size(min = 8, max = 72) String password) {
    }

    public record LoginRequest(@NotBlank @Size(max = 30) String username, @NotBlank @Size(max = 72) String password) {
    }

    public record LoginResponse(String token, String username, Role role) {
    }

    private final AppUserRepository users;
    private final PasswordEncoder passwordEncoder;
    private final TokenService tokenService;

    public AuthController(AppUserRepository users, PasswordEncoder passwordEncoder, TokenService tokenService) {
        this.users = users;
        this.passwordEncoder = passwordEncoder;
        this.tokenService = tokenService;
    }

    @PostMapping("/register")
    public LoginResponse register(@Valid @RequestBody RegisterRequest request) {
        String username = request.username().toLowerCase(Locale.ROOT);
        ApiException taken = new ApiException(HttpStatus.CONFLICT, "This username is taken.");
        if (username.equals(ModeratorSeeder.USERNAME) || username.startsWith("demo")
                || users.findByUsername(username).isPresent()) {
            throw taken;
        }
        try {
            users.saveAndFlush(new AppUser(username, passwordEncoder.encode(request.password()), Role.USER));
        } catch (DataIntegrityViolationException e) {
            throw taken; // two people chose the same name at the same moment
        }
        return response(username, Role.USER);
    }

    @PostMapping("/login")
    public LoginResponse login(@Valid @RequestBody LoginRequest request) {
        AppUser user = users.findByUsername(request.username().toLowerCase(Locale.ROOT))
                .filter(u -> passwordEncoder.matches(request.password(), u.getPasswordHash()))
                // Same message for a wrong name and a wrong password
                .orElseThrow(() -> new ApiException(HttpStatus.UNAUTHORIZED, "Wrong username or password."));
        return response(user.getUsername(), user.getRole());
    }

    /** One click for visitors who want to see the moderation page. */
    @PostMapping("/demo-moderator")
    public LoginResponse demoModerator() {
        return response("demo_moderator", Role.DEMO_MODERATOR);
    }

    private LoginResponse response(String username, Role role) {
        return new LoginResponse(tokenService.createToken(username, role), username, role);
    }
}
