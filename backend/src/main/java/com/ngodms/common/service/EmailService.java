package com.ngodms.common.service;

import lombok.RequiredArgsConstructor;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.mail.MailException;
import org.springframework.mail.SimpleMailMessage;
import org.springframework.mail.javamail.JavaMailSender;
import org.springframework.stereotype.Service;

/**
 * Thin wrapper around JavaMailSender.
 *
 * All email sending goes through this one class so:
 *   1. The rest of the code never imports JavaMailSender directly.
 *   2. If we switch from SMTP to SendGrid/SES later, only this file changes.
 *   3. Any send failure logs the error but does NOT crash the caller — the user
 *      has already successfully completed their action (e.g. registered), and
 *      a failed email should not roll that back.
 *
 * mailSender is optional so the app still starts in test environments where
 * MailSenderAutoConfiguration is excluded. Calls are silently skipped when it
 * is absent.
 */
@Service
public class EmailService {

    private static final Logger log = LoggerFactory.getLogger(EmailService.class);

    // required=false: allows the context to load in tests that exclude mail autoconfiguration.
    @Autowired(required = false)
    private JavaMailSender mailSender;

    @Value("${app.mail.from:noreply@ngo-lms.local}")
    private String fromAddress;

    /**
     * Sends a plain-text email. Swallows MailException so the caller is never
     * interrupted by a transient SMTP failure.
     *
     * @param to      recipient email address
     * @param subject email subject line
     * @param body    plain text body
     */
    public void sendPlainText(String to, String subject, String body) {
        if (mailSender == null) {
            // No SMTP configured — log at debug level only (expected in tests).
            log.debug("Mail not configured; skipping email to {}: {}", to, subject);
            return;
        }
        try {
            SimpleMailMessage message = new SimpleMailMessage();
            message.setFrom(fromAddress);
            message.setTo(to);
            message.setSubject(subject);
            message.setText(body);
            mailSender.send(message);
            log.info("Email sent to {}: {}", to, subject);
        } catch (MailException e) {
            // Log the failure but do not propagate — email is delivery-best-effort.
            log.error("Failed to send email to {}: {}", to, e.getMessage());
        }
    }
}
