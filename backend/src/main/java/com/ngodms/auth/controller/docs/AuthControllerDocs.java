package com.ngodms.auth.controller.docs;

import com.ngodms.auth.dto.AuthResponse;
import com.ngodms.auth.dto.ChangePasswordRequest;
import com.ngodms.auth.dto.ForgotPasswordRequest;
import com.ngodms.auth.dto.LoginRequest;
import com.ngodms.auth.dto.LogoutRequest;
import com.ngodms.auth.dto.RefreshTokenRequest;
import com.ngodms.auth.dto.RegisterRequest;
import com.ngodms.auth.dto.ResetPasswordRequest;
import com.ngodms.common.response.ApiResponse;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestHeader;

/** Swagger docs for AuthController. this interface holds ONLY the
 *  @Operation/@ApiResponse annotations; AuthController implements it and
 *  springdoc reads the annotations from the inherited methods. That keeps
 *  endpoint descriptions out of the real business code. Tag + security
 *  scheme are defined once in SwaggerConfig. */
@Tag(name = "Authentication")
public interface AuthControllerDocs {

    @Operation(summary = "Sign in",
            description = "Returns access + refresh tokens. Same error for wrong password, unknown email and deactivated account.")
    @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "200", description = "Authenticated")
    @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "400", description = "Invalid credentials")
    ResponseEntity<ApiResponse<AuthResponse>> login(@RequestBody LoginRequest request);

    @Operation(summary = "Register a STUDENT account")
    @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "201", description = "Account created")
    @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "400", description = "Validation failed or email already registered")
    ResponseEntity<ApiResponse<AuthResponse>> register(@RequestBody RegisterRequest request);

    @Operation(summary = "Exchange a refresh token for new tokens")
    @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "200", description = "New token pair issued")
    @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "400", description = "Refresh token invalid or expired")
    ResponseEntity<ApiResponse<AuthResponse>> refresh(@RequestBody RefreshTokenRequest request);

    @Operation(summary = "Logout — revoke both access and refresh tokens immediately")
    @SecurityRequirement(name = "bearerAuth")
    @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "200", description = "Logged out")
    ResponseEntity<ApiResponse<Void>> logout(@RequestBody LogoutRequest request);

    @Operation(summary = "Request a password-reset code",
            description = "Issues a 6-digit code valid 15 minutes. Unknown emails receive the "
                    + "same response — no account enumeration. Code is emailed to the user.")
    @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "200", description = "Code issued")
    ResponseEntity<ApiResponse<Void>> forgotPassword(@RequestBody ForgotPasswordRequest request);

    @Operation(summary = "Set a new password using the reset code (single-use, 15-min TTL)")
    @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "200", description = "Password reset")
    @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "400", description = "Code invalid, used or expired")
    ResponseEntity<ApiResponse<Void>> resetPassword(@RequestBody ResetPasswordRequest request);

    @Operation(summary = "Change the caller's own password — presented token is revoked on success")
    @SecurityRequirement(name = "bearerAuth")
    @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "200", description = "Password changed")
    @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "400", description = "Current password incorrect")
    @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "401", description = "No access token supplied")
    ResponseEntity<ApiResponse<Void>> changePassword(
            @RequestBody ChangePasswordRequest request,
            @RequestHeader(value = "Authorization", required = false) String authorization);
}
