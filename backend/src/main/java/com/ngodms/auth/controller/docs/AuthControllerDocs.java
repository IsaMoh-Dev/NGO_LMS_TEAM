package com.ngodms.auth.controller.docs;

import com.ngodms.auth.dto.AuthResponse;
import com.ngodms.auth.dto.ChangePasswordRequest;
import com.ngodms.auth.dto.ForgotPasswordRequest;
import com.ngodms.auth.dto.LoginRequest;
import com.ngodms.auth.dto.RefreshTokenRequest;
import com.ngodms.auth.dto.RegisterRequest;
import com.ngodms.auth.dto.ResetPasswordRequest;
import com.ngodms.common.response.ApiResponse;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestHeader;

/** All Swagger docs for AuthController. The controller stays clean — it implements this interface. */
@Tag(name = "Authentication",
        description = "Login, STUDENT self-registration, token refresh, password reset and change.")
public interface AuthControllerDocs {

    @Operation(summary = "Sign in with email and password",
            description = "Returns access + refresh tokens and user profile. "
                    + "Identical error for wrong password, unknown email and deactivated account.")
    @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "200", description = "Authenticated")
    @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "400", description = "Invalid credentials")
    ResponseEntity<ApiResponse<AuthResponse>> login(@RequestBody LoginRequest request);

    @Operation(summary = "Create a STUDENT account",
            description = "Public self-registration. Role is always STUDENT.")
    @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "201", description = "Account created")
    @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "400", description = "Validation failed or email already registered")
    ResponseEntity<ApiResponse<AuthResponse>> register(@RequestBody RegisterRequest request);

    @Operation(summary = "Exchange a refresh token for new tokens",
            description = "Only refresh-type tokens are accepted here.")
    @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "200", description = "New token pair issued")
    @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "400", description = "Refresh token invalid or expired")
    ResponseEntity<ApiResponse<AuthResponse>> refresh(@RequestBody RefreshTokenRequest request);

    @Operation(summary = "Request a password-reset code",
            description = "Issues a 6-digit code valid for 15 minutes. "
                    + "Unknown emails receive a generic response. "
                    + "In production deliver by email/SMS; here the code is in response.data for testability.")
    @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "200", description = "Code issued")
    ResponseEntity<ApiResponse<String>> forgotPassword(@RequestBody ForgotPasswordRequest request);

    @Operation(summary = "Set a new password using the reset code",
            description = "The 6-digit code is single-use and expires after 15 minutes.")
    @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "200", description = "Password reset")
    @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "400", description = "Code invalid, used or expired")
    ResponseEntity<ApiResponse<Void>> resetPassword(@RequestBody ResetPasswordRequest request);

    @Operation(summary = "Change the caller's own password",
            description = "Requires the current password. Presented token is revoked on success.")
    @SecurityRequirement(name = "bearerAuth")
    @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "200", description = "Password changed; token revoked")
    @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "400", description = "Current password incorrect")
    @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "401", description = "No access token supplied")
    ResponseEntity<ApiResponse<Void>> changePassword(
            @RequestBody ChangePasswordRequest request,
            @RequestHeader(value = "Authorization", required = false) String authorization);
}
