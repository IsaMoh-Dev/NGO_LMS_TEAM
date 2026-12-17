package com.ngodms.user.controller;

import com.ngodms.common.response.ApiResponse;
import com.ngodms.config.SecurityUtils;
import com.ngodms.user.dto.UserRequest;
import com.ngodms.user.dto.UserResponse;
import com.ngodms.user.service.UserService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

/**
 * Self-service profile endpoints accessible to any authenticated account —
 * student, instructor or admin. For admin-level account management (role changes,
 * activation) use /api/users instead.
 */
@Tag(name = "My profile", description = "Read and update your own profile. Available to every authenticated role.")
@SecurityRequirement(name = "bearerAuth")
@RestController
@RequestMapping("/api/users/me")
@RequiredArgsConstructor
public class ProfileController {

    private final UserService userService;

    @Operation(summary = "Fetch the caller's own profile")
    @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "200", description = "Profile returned")
    @GetMapping
    public ResponseEntity<ApiResponse<UserResponse>> getMyProfile() {
        return ResponseEntity.ok(ApiResponse.success(
                userService.getMyProfile(SecurityUtils.currentEmail())));
    }

    @Operation(summary = "Update the caller's own fullName or phoneNumber",
            description = "Only fullName and phoneNumber may be changed here. "
                    + "Email, role and active-flag changes require an admin token at PUT /api/users/{id}.")
    @ApiResponses({
            @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "200", description = "Profile updated"),
            @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "400", description = "Validation failed")
    })
    @PutMapping
    public ResponseEntity<ApiResponse<UserResponse>> updateMyProfile(
            @Valid @RequestBody UserRequest request) {
        return ResponseEntity.ok(ApiResponse.success("Profile updated",
                userService.updateMyProfile(SecurityUtils.currentEmail(), request)));
    }
}
