package com.ngodms.user.controller.docs;

import com.ngodms.common.response.ApiResponse;
import com.ngodms.common.response.PagedResponse;
import com.ngodms.user.dto.UserRequest;
import com.ngodms.user.dto.UserResponse;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import io.swagger.v3.oas.annotations.Parameter;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestParam;

import java.util.List;

/** Swagger docs for UserController. interface holds ONLY the
 *  @Operation/@ApiResponse annotations; UserController implements it and
 *  springdoc reads them from the inherited methods, keeping business code
 *  clean. Tag + security scheme live in SwaggerConfig. */
@Tag(name = "Users (admin)")
public interface UserControllerDocs {

    @Operation(summary = "List accounts — paged, optional role filter",
            description = "Role: ADMIN, INSTRUCTOR or STUDENT. MANAGER accepted as alias for ADMIN.")
    @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "200", description = "Paged account list")
    ResponseEntity<ApiResponse<PagedResponse<UserResponse>>> getAllUsers(
            @Parameter(description = "Role filter") @RequestParam(required = false) String role,
            @Parameter(description = "Zero-based page index") @RequestParam(defaultValue = "0") int page,
            @Parameter(description = "Page size, capped at 200") @RequestParam(defaultValue = "20") int size,
            @Parameter(description = "Sort as 'property,asc|desc'") @RequestParam(required = false) String sort);

    @Operation(summary = "List INSTRUCTOR accounts")
    @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "200", description = "Instructor list")
    ResponseEntity<ApiResponse<List<UserResponse>>> getInstructors();

    @Operation(summary = "Fetch one account by id")
    @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "200", description = "Account found")
    @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "404", description = "No account with that id")
    ResponseEntity<ApiResponse<UserResponse>> getUserById(@PathVariable Long id);

    @Operation(summary = "Create an account with an explicit role")
    @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "201", description = "Account created")
    @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "400", description = "Validation failed, duplicate email or unsupported role")
    ResponseEntity<ApiResponse<UserResponse>> createUser(@RequestBody UserRequest request);

    @Operation(summary = "Update an account (partial — only supplied fields change)")
    @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "200", description = "Account updated")
    @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "404", description = "No account with that id")
    ResponseEntity<ApiResponse<UserResponse>> updateUser(
            @PathVariable Long id, @RequestBody UserRequest request);

    @Operation(summary = "Delete an account and all its data")
    @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "200", description = "Account deleted")
    @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "404", description = "No account with that id")
    ResponseEntity<ApiResponse<Void>> deleteUser(@PathVariable Long id);
}
