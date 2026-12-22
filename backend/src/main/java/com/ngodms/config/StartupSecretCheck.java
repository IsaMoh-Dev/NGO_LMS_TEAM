package com.ngodms.config;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.CommandLineRunner;
import org.springframework.core.annotation.Order;
import org.springframework.stereotype.Component;

/**
 * Runs at startup and logs a WARN for every secret that is still using
 * the insecure development default. It never blocks startup — a warning
 * is enough to alert operators without breaking the dev workflow.
 *
 * Order(1) runs this before AdminBootstrap (Order default = Integer.MAX_VALUE).
 */
@Component
@Order(1)
public class StartupSecretCheck implements CommandLineRunner {

    private static final Logger log = LoggerFactory.getLogger(StartupSecretCheck.class);

    private static final String DEV_JWT_SECRET   = "ngo-lms-dev-secret-key-32chars-min!!";
    private static final String DEV_DB_PASSWORD  = "Isa*384#";
    private static final String DEV_ADMIN_PASS   = "Admin*384#";

    @Value("${jwt.secret}")
    private String jwtSecret;

    @Value("${spring.datasource.password:}")
    private String dbPassword;

    @Value("${app.admin.password:}")
    private String adminPassword;

    @Value("${spring.mail.username:}")
    private String mailUser;

    @Override
    public void run(String... args) {
        if (DEV_JWT_SECRET.equals(jwtSecret)) {
            log.warn("SECURITY: jwt.secret is using the dev default. Set JWT_SECRET env var in production.");
        }
        if (DEV_DB_PASSWORD.equals(dbPassword)) {
            log.warn("SECURITY: spring.datasource.password is using the dev default. Set DB_PASSWORD env var in production.");
        }
        if (DEV_ADMIN_PASS.equals(adminPassword)) {
            log.warn("SECURITY: app.admin.password is using the dev default. Set ADMIN_PASSWORD env var in production.");
        }
        if (mailUser == null || mailUser.isBlank()) {
            log.warn("CONFIG: spring.mail.username is not set. Email delivery will fail silently. Set MAIL_USER env var.");
        }
    }
}
