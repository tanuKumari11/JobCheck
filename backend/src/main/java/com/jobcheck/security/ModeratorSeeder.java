package com.jobcheck.security;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.ApplicationArguments;
import org.springframework.boot.ApplicationRunner;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;

/** Creates the moderator the first time the app starts with MODERATOR_PASSWORD set. */
@Component
public class ModeratorSeeder implements ApplicationRunner {

    static final String USERNAME = "moderator";

    private final AppUserRepository users;
    private final PasswordEncoder passwordEncoder;
    private final String password;

    public ModeratorSeeder(AppUserRepository users, PasswordEncoder passwordEncoder,
                           @Value("${app.moderator-password}") String password) {
        this.users = users;
        this.passwordEncoder = passwordEncoder;
        this.password = password;
    }

    @Override
    public void run(ApplicationArguments args) {
        if (!password.isBlank() && users.findByUsername(USERNAME).isEmpty()) {
            users.save(new AppUser(USERNAME, passwordEncoder.encode(password), Role.MODERATOR));
        }
    }
}
