package com.ngodms.auth.service;

import com.ngodms.auth.dto.ResetPasswordRequest;
import com.ngodms.auth.dto.ForgotPasswordRequest;
import com.ngodms.auth.dto.AuthResponse;
import com.ngodms.auth.dto.ChangePasswordRequest;
import com.ngodms.auth.dto.LoginRequest;
import com.ngodms.auth.dto.LogoutRequest;
import com.ngodms.auth.dto.RegisterRequest;
import com.ngodms.common.exception.BadRequestException;
import com.ngodms.common.service.EmailService;
import com.ngodms.config.security.JwtRevocationService;
import com.ngodms.config.security.JwtUtil;
import com.ngodms.config.security.RateLimiter;
import com.ngodms.user.dto.UserResponse;
import com.ngodms.user.model.PasswordResetToken;
import com.ngodms.user.model.User;
import com.ngodms.user.repository.PasswordResetTokenRepository;
import com.ngodms.user.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.security.SecureRandom;
import java.time.LocalDateTime;
import java.util.Locale;

/**
 * Handles login, registration, password reset, and token refresh.
 *
 * Key design decisions:
 *   1. Login uses ONE generic error for all failures — prevents email enumeration.
 *   2. Registration always creates STUDENT accounts — privileged roles only via admin.
 *   3. Password change revokes the old access token so it can't be replayed.
 *   4. Reset codes are stored in the DB (survive restarts) and emailed to the user.
 *   5. Logout revokes both the access token and the refresh token.
 *   6. Refresh token rotation: each /refresh call invalidates the used refresh token
 *      so a stolen token can only be used once before it is blacklisted.
 */
@Service
@RequiredArgsConstructor
public class AuthService {

    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;
    private final JwtUtil jwtUtil;
    private final JwtRevocationService revocationService;
    private final PasswordResetTokenRepository resetTokenRepository;
    private final EmailService emailService;
    private final RateLimiter rateLimiter;

    @Transactional(readOnly = true)
    public AuthResponse login(LoginRequest request) {
        String email = request.getEmail() == null
                ? ""
                : request.getEmail().trim().toLowerCase(Locale.ROOT);

        // One generic message for unknown emails, wrong passwords and deactivated
        // accounts alike, so login cannot be used to enumerate registered emails.
        final String genericFailure = "Email or password is incorrect.";

        // Block after 10 failures in 60 seconds — prevents brute-force attacks.
        rateLimiter.checkLimit(email);

        User user = userRepository.findByEmail(email)
                .orElseThrow(() -> {
                    rateLimiter.recordFailure(email);
                    return new BadRequestException(genericFailure);
                });

        if (Boolean.FALSE.equals(user.getActive())
                || !passwordEncoder.matches(request.getPassword(), user.getPassword())) {
            rateLimiter.recordFailure(email);
            throw new BadRequestException(genericFailure);
        }

        // Clear counter on successful login.
        rateLimiter.reset(email);
        return buildAuthResponse(user, "Signed in successfully.");
    }

    @Transactional
    public AuthResponse register(RegisterRequest request) {
        String email = request.getEmail().trim().toLowerCase(Locale.ROOT);

        // Block mass account-creation from the same email address.
        rateLimiter.checkLimit("register:" + email);

        if (userRepository.existsByEmail(email)) {
            rateLimiter.recordFailure("register:" + email);
            throw new BadRequestException("An account with this email already exists.");
        }

        // Public registration always creates STUDENT accounts. Privileged roles can only
        // be granted through the admin-only user management endpoints.
        User user = new User();
        user.setFullName(request.getFullName().trim());
        user.setEmail(email);
        user.setPassword(passwordEncoder.encode(request.getPassword()));
        user.setRole("STUDENT");
        user.setActive(true);

        try {
            userRepository.save(user);
        } catch (DataIntegrityViolationException e) {
            throw new BadRequestException("An account with this email already exists.");
        }
        rateLimiter.reset("register:" + email);
        return buildAuthResponse(user, "Account created successfully.");
    }

    /**
     * Revokes both the access token and the refresh token so neither can be used
     * again. The JwtRevocationService blacklists them until their natural expiry.
     * After that the tokens are pruned automatically.
     */
    public void logout(LogoutRequest request) {
        revocationService.revoke(request.getToken());
        revocationService.revoke(request.getRefreshToken());
    }

    /**
     * Changes the caller's own password (identified by the JWT email) and revokes the
     * presented access token so it cannot be replayed.
     */
    @Transactional
    public void changePassword(ChangePasswordRequest request, String currentEmail, String rawBearerToken) {
        User user = userRepository.findByEmail(currentEmail)
                .orElseThrow(() -> new BadRequestException("Account not found."));

        if (!passwordEncoder.matches(request.getCurrentPassword(), user.getPassword())) {
            throw new BadRequestException("Current password is incorrect.");
        }

        user.setPassword(passwordEncoder.encode(request.getNewPassword()));
        userRepository.save(user);

        if (rawBearerToken != null && rawBearerToken.startsWith("Bearer ")) {
            revocationService.revoke(rawBearerToken.substring(7));
        }
    }

    @Transactional(readOnly = true)
    public AuthResponse refresh(String refreshToken) {
        if (!jwtUtil.isTokenValid(refreshToken) || !jwtUtil.isRefreshToken(refreshToken)) {
            throw new BadRequestException("Refresh token is invalid or expired.");
        }
        String email = jwtUtil.extractEmail(refreshToken);
        User user = userRepository.findByEmail(email)
                .orElseThrow(() -> new BadRequestException("Refresh token is invalid or expired."));

        if (Boolean.FALSE.equals(user.getActive())) {
            throw new BadRequestException("Refresh token is invalid or expired.");
        }

        // Rotate: revoke the presented refresh token so it can never be reused.
        // A stolen refresh token cannot be used twice — the first use invalidates it.
        revocationService.revoke(refreshToken);

        return buildAuthResponse(user, "Token refreshed.");
    }

    private AuthResponse buildAuthResponse(User user, String message) {
        AuthResponse resp = new AuthResponse();
        resp.setToken(jwtUtil.generateAccessToken(user));
        resp.setRefreshToken(jwtUtil.generateRefreshToken(user));
        resp.setUser(UserResponse.from(user));
        resp.setMessage(message);
        return resp;
    }

    /**
     * Issues a 6-digit reset code valid for 15 minutes. Any previous tokens for
     * the account are discarded first. Unknown emails are silently ignored so
     * registered emails cannot be enumerated.
     *
     * The code is emailed to the user — it is never returned in the API response.
     */
    @Transactional
    public void forgotPassword(ForgotPasswordRequest request) {
        String email = request.getEmail().trim().toLowerCase(Locale.ROOT);
        User[] holder = new User[1];
        userRepository.findByEmail(email).ifPresent(u -> holder[0] = u);

        // Unknown email — do nothing, return same response (no enumeration).
        if (holder[0] == null) return;

        // Rate-limit reset-code requests to prevent spamming the email endpoint.
        rateLimiter.checkLimit("reset:" + email);

        // Discard any old codes before issuing a new one.
        resetTokenRepository.deleteByUserId(holder[0].getId());
        String code = String.format("%06d", new SecureRandom().nextInt(1_000_000));

        PasswordResetToken token = new PasswordResetToken();
        token.setUser(holder[0]);
        token.setCode(code);
        token.setExpiresAt(LocalDateTime.now().plusMinutes(15));
        resetTokenRepository.save(token);

        // Record each request so the rate limiter can block spamming.
        rateLimiter.recordFailure("reset:" + email);

        // Send the code by email. EmailService swallows SMTP failures so this
        // method does not roll back if the mail server is temporarily down.
        emailService.sendPlainText(
                email,
                "Your NGO LMS password reset code",
                "Your password reset code is: " + code + "\n\n"
                        + "It expires in 15 minutes. If you did not request this, ignore this email."
        );
    }

    /**
     * Verifies the 6-digit code and sets the new password. The code is single-use:
     * it is marked used immediately after verification.
     */
    @Transactional
    public void resetPassword(ResetPasswordRequest request) {
        PasswordResetToken token = resetTokenRepository
                .findByCodeAndUsedFalse(request.getCode())
                .orElseThrow(() -> new BadRequestException(
                        "Reset code is invalid or has already been used."));

        if (token.getExpiresAt().isBefore(LocalDateTime.now())) {
            throw new BadRequestException("Reset code has expired. Please request a new one.");
        }

        User user = token.getUser();
        user.setPassword(passwordEncoder.encode(request.getNewPassword()));
        userRepository.save(user);

        token.setUsed(true);
        resetTokenRepository.save(token);
    }
}
