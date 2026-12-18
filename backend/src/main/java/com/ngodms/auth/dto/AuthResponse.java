package com.ngodms.auth.dto;

import com.ngodms.user.dto.UserResponse;
import lombok.Data;

/** Returned by login, register and refresh. Contains both token types and the caller's profile. */
@Data
public class AuthResponse {
    private String token;
    private String refreshToken;
    private UserResponse user;
    private String message;
}
