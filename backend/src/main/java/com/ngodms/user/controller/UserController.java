package com.ngodms.user.controller;

import com.ngodms.common.response.ApiResponse;
import com.ngodms.common.response.PagedResponse;
import com.ngodms.common.web.Paging;
import com.ngodms.user.controller.docs.UserControllerDocs;
import com.ngodms.user.dto.UserRequest;
import com.ngodms.user.dto.UserResponse;
import com.ngodms.user.service.UserService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;
import java.util.Set;

/**
 * ADMIN-ONLY account management.
 *
 * Study note: @PreAuthorize on the class guards EVERY endpoint here —
 * only ADMINs can create, edit or delete accounts. Students and
 * instructors use ProfileController (/api/users/me) instead.
 * Deleting a user is FK-safe: their enrollments, attempts, attendance,
 * certificates and submissions are cleaned first (see UserService).
 * Swagger docs live in UserControllerDocs.
 */
@RestController
@RequestMapping("/api/users")
@RequiredArgsConstructor
@PreAuthorize("hasRole('ADMIN')")
public class UserController implements UserControllerDocs {

    // Sort whitelist for the paged account listing.
    private static final Set<String> SORTABLE_PROPERTIES =
            Set.of("id", "fullName", "email", "createdAt", "updatedAt");

    private final UserService userService;

    @GetMapping
    public ResponseEntity<ApiResponse<PagedResponse<UserResponse>>> getAllUsers(
            @RequestParam(required = false) String role,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "20") int size,
            @RequestParam(required = false) String sort) {
        var pageable = Paging.pageable(page, size, sort, SORTABLE_PROPERTIES);
        return ResponseEntity.ok(ApiResponse.success(userService.getAllUsers(role, pageable)));
    }

    // Shortcut list of instructors — feeds the course create form.
    @GetMapping("/instructors")
    public ResponseEntity<ApiResponse<List<UserResponse>>> getInstructors() {
        return ResponseEntity.ok(ApiResponse.success(userService.getInstructors()));
    }

    @GetMapping("/{id}")
    public ResponseEntity<ApiResponse<UserResponse>> getUserById(@PathVariable Long id) {
        return ResponseEntity.ok(ApiResponse.success(userService.getUserById(id)));
    }

    @PostMapping
    public ResponseEntity<ApiResponse<UserResponse>> createUser(
            @Valid @RequestBody UserRequest request) {
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(ApiResponse.success("User created", userService.createUser(request)));
    }

    @PutMapping("/{id}")
    public ResponseEntity<ApiResponse<UserResponse>> updateUser(
            @PathVariable Long id,
            @Valid @RequestBody UserRequest request) {
        return ResponseEntity.ok(ApiResponse.success("User updated", userService.updateUser(id, request)));
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<ApiResponse<Void>> deleteUser(@PathVariable Long id) {
        userService.deleteUser(id);
        return ResponseEntity.ok(ApiResponse.success("User deleted", null));
    }
}
