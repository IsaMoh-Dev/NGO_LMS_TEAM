package com.ngodms.auth.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;
import lombok.Data;

@Data
@Schema(description = "Consumes the reset code and sets a new password.")
public class ResetPasswordRequest {

    @Schema(description = "6-digit code from the forgot-password response", requiredMode = Schema.RequiredMode.REQUIRED)
    @NotBlank(message = "Reset code is required")
    private String code;

    @Schema(description = "New password: 8-72 characters with upper-case, lower-case and a digit",
            requiredMode = Schema.RequiredMode.REQUIRED)
    @NotBlank(message = "New password is required")
    @Size(min = 8, max = 72, message = "Password must be between 8 and 72 characters")
    @Pattern(regexp = "^(?=.*[a-z])(?=.*[A-Z])(?=.*\\d).+$",
            message = "Password must contain at least one upper-case letter, one lower-case letter and one digit")
    private String newPassword;
}
