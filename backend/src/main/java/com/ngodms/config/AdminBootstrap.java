package com.ngodms.config;

import com.ngodms.user.model.User;
import com.ngodms.user.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.CommandLineRunner;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;

/**
 * Creates the first ADMIN account on startup if it doesn't exist yet.
 *
 * Without this, a fresh database would be locked out — public registration only
 * creates STUDENT accounts, and user management requires an ADMIN token.
 *
 * Credentials are read from environment variables (ADMIN_EMAIL / ADMIN_PASSWORD),
 * falling back to app.admin.* properties, then to hardcoded dev defaults.
 * Running again after the account exists does nothing (idempotent).
 */
@Component
@RequiredArgsConstructor
public class AdminBootstrap implements CommandLineRunner {

    private static final Logger log = LoggerFactory.getLogger(AdminBootstrap.class);
    private static final String DEFAULT_ADMIN_EMAIL    = "admin@ngo.local";
    // Must match the app.admin.password default in application.properties.
    private static final String DEFAULT_ADMIN_PASSWORD = "Admin*384#";

    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;

    @Value("${app.admin.email:" + DEFAULT_ADMIN_EMAIL + "}")
    private String adminEmail;

    @Value("${app.admin.password:" + DEFAULT_ADMIN_PASSWORD + "}")
    private String adminPassword;

    @Value("${app.admin.full-name:System Administrator}")
    private String adminFullName;

    @Override
    public void run(String... args) {
        String email    = envOrDefault("ADMIN_EMAIL",    adminEmail).trim().toLowerCase();
        String password = envOrDefault("ADMIN_PASSWORD", adminPassword);
        String fullName = envOrDefault("ADMIN_FULL_NAME", adminFullName);

        // Skip if the admin account already exists.
        if (userRepository.existsByEmail(email)) return;

        if (DEFAULT_ADMIN_PASSWORD.equals(password)) {
            log.warn("Admin bootstrap is using the development default password. "
                    + "Set ADMIN_PASSWORD in production.");
        }

        User admin = new User();
        admin.setFullName(fullName);
        admin.setEmail(email);
        admin.setPassword(passwordEncoder.encode(password));
        admin.setRole("ADMIN");
        admin.setActive(true);
        userRepository.save(admin);

        log.info("Bootstrapped ADMIN account '{}'.", email);
    }

    /** Returns the env var value, or the fallback if the var is absent or blank. */
    private static String envOrDefault(String name, String fallback) {
        String value = System.getenv(name);
        return value == null || value.isBlank() ? fallback : value;
    }
}
