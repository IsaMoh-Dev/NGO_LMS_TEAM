package com.ngodms.auth.controller;

import com.ngodms.auth.dto.AuthResponse;
import com.ngodms.auth.dto.ChangePasswordRequest;
import com.ngodms.auth.dto.ForgotPasswordRequest;
import com.ngodms.auth.dto.LoginRequest;
import com.ngodms.auth.dto.RefreshTokenRequest;
import com.ngodms.auth.dto.RegisterRequest;
import com.ngodms.auth.dto.ResetPasswordRequest;
import com.ngodms.auth.service.AuthService;
import com.ngodms.common.response.ApiResponse;
import com.ngodms.config.SecurityUtils;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import io.swagger.v3.oas.annotations.tags.Tag;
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
 * Public authentication endpoints. Login and registration are open to anyone;
 * token refresh is open by design (it already requires a valid refresh token);
 * change-password requires an access token.
 */
@Tag(name = "Authentication", description = "Login, STUDENT self-registration, token refresh, password change.")
@RestController
@RequestMapping("/api/auth")
@RequiredArgsConstructor
public class AuthController {

    private final AuthService authService;

    @Operation(summary = "Sign in with email and password",
            description = "Returns an access token, a refresh token and the account profile. "
                    + "Unknown email, wrong password and deactivated account all fail with the "
                    + "same message to prevent account enumeration.")
    @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "200", description = "Authenticated")
    @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "400", description = "Invalid credentials")
    @PostMapping("/login")
    public ResponseEntity<ApiResponse<AuthResponse>> login(@Valid @RequestBody LoginRequest request) {
        return ResponseEntity.ok(ApiResponse.success(authService.login(request)));
    }

    @Operation(summary = "Create a STUDENT account",
            description = "Public self-registration. The role is always STUDENT regardless of any "
                    + "request body content; privileged roles are granted only by admins.")
    @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "201", description = "Account created")
    @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "400", description = "Validation failed or email already registered")
    @PostMapping("/register")
    public ResponseEntity<ApiResponse<AuthResponse>> register(
            @Valid @RequestBody RegisterRequest request) {
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(ApiResponse.success(authService.register(request)));
    }

    @Operation(summary = "Exchange a refresh token for new tokens",
            description = "Only tokens of refresh type are accepted here; they never authorize API calls.")
    @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "200", description = "New token pair issued")
    @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "400", description = "Refresh token invalid or expired")
    @PostMapping("/refresh")
    public ResponseEntity<ApiResponse<AuthResponse>> refresh(
            @Valid @RequestBody RefreshTokenRequest request) {
        return ResponseEntity.ok(ApiResponse.success(authService.refresh(request.getRefreshToken())));
    }

    @Operation(summary = "Request a password-reset code",
            description = "Issues a 6-digit code valid for 15 minutes. Unknown emails receive a "
                    + "generic response to prevent account enumeration. "
                    + "In production, the code is delivered by email; here it is returned in the response body for testability.")
    @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "200", description = "Code issued (or silently ignored for unknown emails)")
    @PostMapping("/forgot-password")
    public ResponseEntity<ApiResponse<String>> forgotPassword(
            @Valid @RequestBody ForgotPasswordRequest request) {
        String code = authService.forgotPassword(request);
        // Always return the same message; the code is in the data field for testing.
        return ResponseEntity.ok(ApiResponse.success(
                "If that email is registered you will receive a reset code.", code));
    }

    @Operation(summary = "Set a new password using the reset code",
            description = "The 6-digit code from forgot-password is single-use and expires after 15 minutes.")
    @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "200", description = "Password reset")
    @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "400", description = "Code invalid, used or expired")
    @PostMapping("/reset-password")
    public ResponseEntity<ApiResponse<Void>> resetPassword(
            @Valid @RequestBody ResetPasswordRequest request) {
        authService.resetPassword(request);
        return ResponseEntity.ok(ApiResponse.success("Password has been reset. Please log in.", null));
    }

    /**
     * Changes the password of the authenticated caller only. The target account is
     * derived from the JWT principal; user identifiers in the request body are ignored,
     * and the presented access token is revoked so it cannot be replayed.
     */
    @Operation(summary = "Change the caller's own password")
    @SecurityRequirement(name = "bearerAuth")
    @ApiResponses({
            @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "200", description = "Password changed; presented token revoked"),
            @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "400", description = "Current password incorrect or new password too weak"),
            @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "401", description = "No access token supplied")
    })
    @PutMapping("/password")
    public ResponseEntity<ApiResponse<Void>> changePassword(
            @Valid @RequestBody ChangePasswordRequest request,
            @RequestHeader(value = HttpHeaders.AUTHORIZATION, required = false) String authorization) {
        authService.changePassword(request, SecurityUtils.currentEmail(), authorization);
        return ResponseEntity.ok(ApiResponse.success("Password changed successfully.", null));
    }
}
