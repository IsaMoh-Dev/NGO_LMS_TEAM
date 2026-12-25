package com.ngodms.auth.controller;

import com.ngodms.auth.controller.docs.AuthControllerDocs;
import com.ngodms.auth.dto.AuthResponse;
import com.ngodms.auth.dto.ChangePasswordRequest;
import com.ngodms.auth.dto.ForgotPasswordRequest;
import com.ngodms.auth.dto.LoginRequest;
import com.ngodms.auth.dto.LogoutRequest;
import com.ngodms.auth.dto.RefreshTokenRequest;
import com.ngodms.auth.dto.RegisterRequest;
import com.ngodms.auth.dto.ResetPasswordRequest;
import com.ngodms.auth.service.AuthService;
import com.ngodms.common.response.ApiResponse;
import com.ngodms.config.security.SecurityUtils;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestHeader;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

/**
 * AUTH controller — the login gate of the whole API.
 *
 * these endpoints are PUBLIC (whitelisted in SecurityConfig)
 * because you must be able to login before you have a token.
 * Token lifetime flow: /login -> access token (short) + refresh token
 * (long). When the access token expires, /refresh swaps the refresh token
 * for a new pair — the user never logs in again unless they logout.
 * Swagger docs live in AuthControllerDocs.
 */
@RestController
@RequestMapping("/api/auth")
@RequiredArgsConstructor
public class AuthController implements AuthControllerDocs {

    private final AuthService authService;

    // Verify email+password; returns tokens and the account's role.
    @PostMapping("/login")
    public ResponseEntity<ApiResponse<AuthResponse>> login(@Valid @RequestBody LoginRequest request) {
        return ResponseEntity.ok(ApiResponse.success(authService.login(request)));
    }

    // Self sign-up — always creates a STUDENT account (role is forced
    // in the service; privileged roles are created only by ADMIN).
    @PostMapping("/register")
    public ResponseEntity<ApiResponse<AuthResponse>> register(
            @Valid @RequestBody RegisterRequest request) {
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(ApiResponse.success(authService.register(request)));
    }

    // Exchange a still-valid refresh token for a fresh access token.
    @PostMapping("/refresh")
    public ResponseEntity<ApiResponse<AuthResponse>> refresh(
            @Valid @RequestBody RefreshTokenRequest request) {
        return ResponseEntity.ok(ApiResponse.success(authService.refresh(request.getRefreshToken())));
    }

    // Revoke both tokens immediately so they cannot be replayed after logout.
    // The client should also delete the tokens from local storage.
    @PostMapping("/logout")
    public ResponseEntity<ApiResponse<Void>> logout(@Valid @RequestBody LogoutRequest request) {
        authService.logout(request);
        return ResponseEntity.ok(ApiResponse.success("Logged out successfully.", null));
    }

    // Password reset step 1: request a reset code. The code itself is only
    // emailed/stored — it is NEVER returned in this HTTP response, so an
    // attacker cannot harvest codes for random emails.
    @PostMapping("/forgot-password")
    public ResponseEntity<ApiResponse<Void>> forgotPassword(
            @Valid @RequestBody ForgotPasswordRequest request) {
        authService.forgotPassword(request);
        // Always the same message — known and unknown emails get identical responses.
        return ResponseEntity.ok(ApiResponse.success(
                "If that email is registered, a reset code has been sent.", null));
    }

    // Password reset step 2: submit the emailed code + new password.
    @PostMapping("/reset-password")
    public ResponseEntity<ApiResponse<Void>> resetPassword(
            @Valid @RequestBody ResetPasswordRequest request) {
        authService.resetPassword(request);
        return ResponseEntity.ok(ApiResponse.success("Password has been reset. Please log in.", null));
    }

    // Change password while logged in: needs old password to prove
    // identity, then revokes the old tokens so they die immediately.
    @PutMapping("/password")
    public ResponseEntity<ApiResponse<Void>> changePassword(
            @Valid @RequestBody ChangePasswordRequest request,
            @RequestHeader(value = HttpHeaders.AUTHORIZATION, required = false) String authorization) {
        authService.changePassword(request, SecurityUtils.currentEmail(), authorization);
        return ResponseEntity.ok(ApiResponse.success("Password changed successfully.", null));
    }
}
