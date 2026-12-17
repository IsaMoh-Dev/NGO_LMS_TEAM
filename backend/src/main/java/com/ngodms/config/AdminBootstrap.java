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
 * Guarantees a first ADMIN account exists without relying on public registration,
 * which only ever creates STUDENT accounts. Without this seeder, a fresh database
 * could never produce its first admin: registration is learner-only and every user
 * management endpoint requires an admin token.
 *
 * Credential resolution precedence for each field:
 *   environment variable (ADMIN_EMAIL / ADMIN_PASSWORD / ADMIN_FULL_NAME)
 *   -> "app.admin.*" property -> hardcoded local-development default.
 */
@Component
@RequiredArgsConstructor
public class AdminBootstrap implements CommandLineRunner {

    private static final Logger log = LoggerFactory.getLogger(AdminBootstrap.class);
    private static final String DEFAULT_ADMIN_EMAIL = "admin@ngo.local";
    private static final String DEFAULT_ADMIN_PASSWORD = "ChangeMe1!";

    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;

    // Fallback values only; environment variables take precedence at runtime.
    @Value("${app.admin.email:" + DEFAULT_ADMIN_EMAIL + "}")
    private String adminEmail;

    @Value("${app.admin.password:" + DEFAULT_ADMIN_PASSWORD + "}")
    private String adminPassword;

    @Value("${app.admin.full-name:System Administrator}")
    private String adminFullName;

    /**
     * Idempotent: when the admin email already exists, this runner returns without
     * touching the row — restarts never duplicate the account and never reset an
     * existing admin's password or role.
     */
    @Override
    public void run(String... args) {
        String email = envOrDefault("ADMIN_EMAIL", adminEmail).trim().toLowerCase();
        String password = envOrDefault("ADMIN_PASSWORD", adminPassword);
        String fullName = envOrDefault("ADMIN_FULL_NAME", adminFullName);

        if (userRepository.existsByEmail(email)) {
            return;
        }

        if (DEFAULT_ADMIN_PASSWORD.equals(password)) {
            log.warn("Admin bootstrap is using the development default password. "
                    + "Set the ADMIN_PASSWORD environment variable in every real deployment.");
        }

        User admin = new User();
        admin.setFullName(fullName);
        admin.setEmail(email);
        admin.setPassword(passwordEncoder.encode(password));
        admin.setRole("ADMIN");
        admin.setActive(true);
        userRepository.save(admin);

        log.info("Bootstrapped ADMIN account '{}' from configured credentials.", email);
    }

    /** Environment variable wins; blank values fall through to the configured default. */
    private static String envOrDefault(String name, String fallback) {
        String value = System.getenv(name);
        return value == null || value.isBlank() ? fallback : value;
    }
}
