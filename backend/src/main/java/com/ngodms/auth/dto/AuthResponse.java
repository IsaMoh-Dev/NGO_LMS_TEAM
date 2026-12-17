package com.ngodms.auth.dto;

import com.ngodms.user.dto.UserResponse;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

@Data
@Schema(description = "Tokens and profile returned by login, registration and refresh.")
public class AuthResponse {

    @Schema(description = "Short-lived JWT used as Authorization: Bearer for API calls")
    private String token;

    @Schema(description = "Long-lived JWT usable only at POST /api/auth/refresh")
    private String refreshToken;

    @Schema(description = "Profile of the authenticated account")
    private UserResponse user;

    @Schema(description = "Human-readable outcome message")
    private String message;
}
