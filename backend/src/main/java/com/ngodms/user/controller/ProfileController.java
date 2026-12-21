package com.ngodms.user.controller;

import com.ngodms.common.response.ApiResponse;
import com.ngodms.config.SecurityUtils;
import com.ngodms.user.controller.docs.ProfileControllerDocs;
import com.ngodms.user.dto.UserRequest;
import com.ngodms.user.dto.UserResponse;
import com.ngodms.user.service.UserService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

/**
 * SELF-SERVICE profile — "my account" for every logged-in role.
 *
 * Study note: there is no {id} in these URLs on purpose — the caller's
 * email comes from their JWT (SecurityUtils.currentEmail()), so a user
 * can only ever read/update THEIR OWN row. Compare with UserController,
 * where ADMINs manage anyone by id.
 * Swagger docs live in ProfileControllerDocs.
 */
@RestController
@RequestMapping("/api/users/me")
@RequiredArgsConstructor
public class ProfileController implements ProfileControllerDocs {

    private final UserService userService;

    @GetMapping
    public ResponseEntity<ApiResponse<UserResponse>> getMyProfile() {
        return ResponseEntity.ok(ApiResponse.success(
                userService.getMyProfile(SecurityUtils.currentEmail())));
    }

    @PutMapping
    public ResponseEntity<ApiResponse<UserResponse>> updateMyProfile(
            @Valid @RequestBody UserRequest request) {
        return ResponseEntity.ok(ApiResponse.success("Profile updated",
                userService.updateMyProfile(SecurityUtils.currentEmail(), request)));
    }
}
