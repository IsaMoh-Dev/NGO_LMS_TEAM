package com.ngodms.auth.dto;

import jakarta.validation.constraints.NotBlank;
import lombok.Data;

/**
 * Logout payload. The client must send BOTH tokens so they can be
 * blacklisted immediately — otherwise the refresh token would stay
 * usable for its full 7-day lifetime after logout.
 */
@Data
public class LogoutRequest {

    // The short-lived access token from the last login/refresh.
    @NotBlank(message = "Access token is required")
    private String token;

    // The long-lived refresh token to also invalidate.
    @NotBlank(message = "Refresh token is required")
    private String refreshToken;
}
