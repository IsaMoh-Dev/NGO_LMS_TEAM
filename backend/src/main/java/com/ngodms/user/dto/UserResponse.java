package com.ngodms.user.dto;

import com.ngodms.user.model.User;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

import java.time.LocalDateTime;

/**
 * Account projection returned to clients. The password hash is never mapped, and
 * the active flag is surfaced as a status string instead of leaking the boolean.
 */
@Data
@Schema(description = "Public projection of an account; never contains credentials.")
public class UserResponse {

    @Schema(description = "Account id")
    private Long id;

    @Schema(description = "Display name")
    private String fullName;

    @Schema(description = "Login email")
    private String email;

    @Schema(description = "Role: ADMIN, INSTRUCTOR or STUDENT")
    private String role;

    @Schema(description = "Contact phone number")
    private String phone;

    @Schema(description = "ACTIVE when sign-in is allowed, INACTIVE otherwise")
    private String status;

    @Schema(description = "Account creation timestamp")
    private LocalDateTime createdAt;

    /** Maps a domain account onto the client-safe projection. */
    public static UserResponse from(User user) {
        UserResponse resp = new UserResponse();
        resp.setId(user.getId());
        resp.setFullName(user.getFullName());
        resp.setEmail(user.getEmail());
        resp.setRole(user.getRole());
        resp.setPhone(user.getPhoneNumber());
        resp.setStatus(Boolean.FALSE.equals(user.getActive()) ? "INACTIVE" : "ACTIVE");
        resp.setCreatedAt(user.getCreatedAt());
        return resp;
    }
}
