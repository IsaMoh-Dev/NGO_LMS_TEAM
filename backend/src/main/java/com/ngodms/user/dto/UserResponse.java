package com.ngodms.user.dto;

import com.ngodms.user.model.User;
import lombok.Data;

import java.time.LocalDateTime;

/** Account projection returned to clients. Never contains the password hash. */
@Data
public class UserResponse {

    private Long id;
    private String fullName;
    private String email;
    private String role;
    private String phone;
    private String bio;
    private String profileImageUrl;
    private String organization;
    /** ACTIVE when sign-in is allowed, INACTIVE otherwise. */
    private String status;
    private LocalDateTime createdAt;

    public static UserResponse from(User user) {
        UserResponse resp = new UserResponse();
        resp.setId(user.getId());
        resp.setFullName(user.getFullName());
        resp.setEmail(user.getEmail());
        resp.setRole(user.getRole());
        resp.setPhone(user.getPhoneNumber());
        resp.setBio(user.getBio());
        resp.setProfileImageUrl(user.getProfileImageUrl());
        resp.setOrganization(user.getOrganization());
        resp.setStatus(Boolean.FALSE.equals(user.getActive()) ? "INACTIVE" : "ACTIVE");
        resp.setCreatedAt(user.getCreatedAt());
        return resp;
    }
}
