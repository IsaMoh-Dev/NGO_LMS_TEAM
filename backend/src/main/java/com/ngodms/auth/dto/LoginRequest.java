package com.ngodms.auth.dto;

import jakarta.validation.constraints.NotBlank;
import lombok.Data;

/** Credentials for POST /api/auth/login. */
@Data
public class LoginRequest {

    @NotBlank(message = "Email is required")
    private String email;

    @NotBlank(message = "Password is required")
    private String password;
}
