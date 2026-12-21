package com.ngodms.auth.service;

import com.ngodms.user.repository.PasswordResetTokenRepository;
import lombok.RequiredArgsConstructor;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;

/**
 * Nightly cleanup job for expired password-reset tokens.
 *
 * Without this:
 *   Every call to POST /api/auth/forgot-password creates a row in password_reset_tokens.
 *   Old expired rows never get cleaned up — the table grows forever.
 *
 * With this:
 *   At midnight every day, any token expired more than 1 hour ago is deleted.
 *   The 1-hour buffer avoids removing tokens that might still be in delivery.
 *
 * @EnableScheduling in BackendApplication activates the cron scheduler.
 */
@Service
@RequiredArgsConstructor
public class TokenCleanupService {

    private static final Logger log = LoggerFactory.getLogger(TokenCleanupService.class);

    private final PasswordResetTokenRepository resetTokenRepository;

    /**
     * Deletes password-reset tokens that expired more than 1 hour ago.
     * Runs daily at midnight (cron: second minute hour day month weekday).
     */
    @Scheduled(cron = "0 0 0 * * *")
    @Transactional
    public void deleteExpiredResetTokens() {
        // Delete tokens expired more than 1 hour ago to avoid removing any that
        // are still in transit (e.g. email delivery in progress).
        LocalDateTime cutoff = LocalDateTime.now().minusHours(1);
        resetTokenRepository.deleteExpiredBefore(cutoff);
        log.info("Expired password-reset tokens cleaned up (cutoff: {}).", cutoff);
    }
}
