package com.ngodms.user.controller.docs;

import com.ngodms.common.response.ApiResponse;
import com.ngodms.user.dto.UserRequest;
import com.ngodms.user.dto.UserResponse;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.RequestBody;

/** Swagger docs for ProfileController. interface holds ONLY the
 *  @Operation/@ApiResponse annotations; ProfileController implements it and
 *  springdoc reads them from the inherited methods, keeping business code
 *  clean. Tag + security scheme live in SwaggerConfig. */
@Tag(name = "My profile")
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
