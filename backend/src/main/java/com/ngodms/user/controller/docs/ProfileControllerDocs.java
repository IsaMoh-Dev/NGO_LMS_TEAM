package com.ngodms.user.controller.docs;

import com.ngodms.common.response.ApiResponse;
import com.ngodms.user.dto.UserRequest;
import com.ngodms.user.dto.UserResponse;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.RequestBody;

/** All Swagger docs for ProfileController. The controller stays clean — it implements this interface. */
@Tag(name = "My profile",
        description = "Read and update your own profile. Available to every authenticated role.")
@SecurityRequirement(name = "bearerAuth")
public interface ProfileControllerDocs {

    @Operation(summary = "Fetch the caller's own profile")
    @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "200", description = "Profile returned")
    ResponseEntity<ApiResponse<UserResponse>> getMyProfile();

    @Operation(summary = "Update the caller's own fullName or phoneNumber",
            description = "Email, role and active-flag changes require an admin token at PUT /api/users/{id}.")
    @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "200", description = "Profile updated")
    @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "400", description = "Validation failed")
    ResponseEntity<ApiResponse<UserResponse>> updateMyProfile(@RequestBody UserRequest request);
}
