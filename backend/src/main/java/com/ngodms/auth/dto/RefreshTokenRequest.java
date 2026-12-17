package com.ngodms.auth.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotBlank;
import lombok.Data;

@Data
@Schema(description = "Payload for POST /api/auth/refresh.")
public class RefreshTokenRequest {

    @Schema(description = "Refresh token obtained at login or a previous refresh",
            requiredMode = Schema.RequiredMode.REQUIRED)
    @NotBlank(message = "Refresh token is required")
    private String refreshToken;
}
