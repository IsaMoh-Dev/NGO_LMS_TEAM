package com.ngodms.auth.controller;

import com.ngodms.auth.controller.docs.AuthControllerDocs;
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
 * Swagger/OpenAPI docs live in AuthControllerDocs.
 */
@RestController
@RequestMapping("/api/auth")
@RequiredArgsConstructor
public class AuthController implements AuthControllerDocs {

    private final AuthService authService;

    @PostMapping("/login")
    public ResponseEntity<ApiResponse<AuthResponse>> login(@Valid @RequestBody LoginRequest request) {
        return ResponseEntity.ok(ApiResponse.success(authService.login(request)));
    }

    @PostMapping("/register")
    public ResponseEntity<ApiResponse<AuthResponse>> register(
            @Valid @RequestBody RegisterRequest request) {
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(ApiResponse.success(authService.register(request)));
    }

    @PostMapping("/refresh")
    public ResponseEntity<ApiResponse<AuthResponse>> refresh(
            @Valid @RequestBody RefreshTokenRequest request) {
        return ResponseEntity.ok(ApiResponse.success(authService.refresh(request.getRefreshToken())));
    }

    @PostMapping("/forgot-password")
    public ResponseEntity<ApiResponse<Void>> forgotPassword(
            @Valid @RequestBody ForgotPasswordRequest request) {
        authService.forgotPassword(request);
        // Always the same message — known and unknown emails get identical responses.
        return ResponseEntity.ok(ApiResponse.success(
                "If that email is registered, a reset code has been sent.", null));
    }

    @PostMapping("/reset-password")
    public ResponseEntity<ApiResponse<Void>> resetPassword(
            @Valid @RequestBody ResetPasswordRequest request) {
        authService.resetPassword(request);
        return ResponseEntity.ok(ApiResponse.success("Password has been reset. Please log in.", null));
    }

    @PutMapping("/password")
    public ResponseEntity<ApiResponse<Void>> changePassword(
            @Valid @RequestBody ChangePasswordRequest request,
            @RequestHeader(value = HttpHeaders.AUTHORIZATION, required = false) String authorization) {
        authService.changePassword(request, SecurityUtils.currentEmail(), authorization);
        return ResponseEntity.ok(ApiResponse.success("Password changed successfully.", null));
    }
}
