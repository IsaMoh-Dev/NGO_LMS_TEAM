package com.ngodms.user.controller;

import com.ngodms.common.response.ApiResponse;
import com.ngodms.common.response.PagedResponse;
import com.ngodms.common.web.Paging;
import com.ngodms.user.dto.UserRequest;
import com.ngodms.user.dto.UserResponse;
import com.ngodms.user.service.UserService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Set;

/**
 * Administrative account management. Every endpoint requires an ADMIN token
 * (class-level @PreAuthorize), which also keeps profile data — emails and phone
 * numbers — out of reach of learner tokens.
 */
@Tag(name = "Users (admin)", description = "ADMIN-only account and role management.")
@SecurityRequirement(name = "bearerAuth")
@RestController
@RequestMapping("/api/users")
@RequiredArgsConstructor
@PreAuthorize("hasRole('ADMIN')")
public class UserController {

    /** Sort columns exposed to clients; anything else falls back to unsorted. */
    private static final Set<String> SORTABLE_PROPERTIES =
            Set.of("id", "fullName", "email", "createdAt", "updatedAt");

    private final UserService userService;

    @Operation(summary = "List accounts, optionally filtered by role, paged",
            description = "Role filter accepts ADMIN, INSTRUCTOR or STUDENT. "
                    + "The legacy MANAGER spelling is also accepted for ADMIN.")
    @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "200", description = "Paged account list")
    @GetMapping
    public ResponseEntity<ApiResponse<PagedResponse<UserResponse>>> getAllUsers(
            @Parameter(description = "Role filter: ADMIN, INSTRUCTOR or STUDENT (legacy names accepted)")
            @RequestParam(required = false) String role,
            @Parameter(description = "Zero-based page index") @RequestParam(defaultValue = "0") int page,
            @Parameter(description = "Page size, capped at 200") @RequestParam(defaultValue = "20") int size,
            @Parameter(description = "Sort as '<property>,asc|desc'; allowed: id, fullName, email, createdAt, updatedAt")
            @RequestParam(required = false) String sort) {
        var pageable = Paging.pageable(page, size, sort, SORTABLE_PROPERTIES);
        return ResponseEntity.ok(ApiResponse.success(userService.getAllUsers(role, pageable)));
    }

    @Operation(summary = "List accounts usable as course instructors",
            description = "Returns all INSTRUCTOR accounts.")
    @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "200", description = "Instructor directory")
    @GetMapping("/instructors")
    public ResponseEntity<ApiResponse<List<UserResponse>>> getInstructors() {
        return ResponseEntity.ok(ApiResponse.success(userService.getInstructors()));
    }

    @Operation(summary = "Fetch one account by id")
    @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "200", description = "Account found")
    @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "404", description = "No account with that id")
    @GetMapping("/{id}")
    public ResponseEntity<ApiResponse<UserResponse>> getUserById(@PathVariable Long id) {
        return ResponseEntity.ok(ApiResponse.success(userService.getUserById(id)));
    }

    @Operation(summary = "Create an account with an explicit role",
            description = "Admins use this to create INSTRUCTOR and other ADMIN accounts; "
                    + "the password must satisfy the same complexity rules as registration.")
    @ApiResponses({
            @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "201", description = "Account created"),
            @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "400", description = "Validation failed, duplicate email or unsupported role")
    })
    @PostMapping
    public ResponseEntity<ApiResponse<UserResponse>> createUser(
            @Valid @RequestBody UserRequest request) {
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(ApiResponse.success("User created", userService.createUser(request)));
    }

    @Operation(summary = "Update an account",
            description = "Partial update: only supplied fields change. Email uniqueness is "
                    + "re-checked, and role accepts legacy spellings.")
    @ApiResponses({
            @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "200", description = "Account updated"),
            @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "400", description = "Validation failed or duplicate email"),
            @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "404", description = "No account with that id")
    })
    @PutMapping("/{id}")
    public ResponseEntity<ApiResponse<UserResponse>> updateUser(
            @PathVariable Long id,
            @Valid @RequestBody UserRequest request) {
        return ResponseEntity.ok(ApiResponse.success("User updated", userService.updateUser(id, request)));
    }

    @Operation(summary = "Delete an account and its history",
            description = "Removes quiz attempts, persisted answers, enrollments, attendance "
                    + "records and certificates, and clears the instructor link on their courses.")
    @ApiResponses({
            @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "200", description = "Account deleted"),
            @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "404", description = "No account with that id")
    })
    @DeleteMapping("/{id}")
    public ResponseEntity<ApiResponse<Void>> deleteUser(@PathVariable Long id) {
        userService.deleteUser(id);
        return ResponseEntity.ok(ApiResponse.success("User deleted", null));
    }
}
