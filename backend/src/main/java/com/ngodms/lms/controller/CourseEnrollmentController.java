package com.ngodms.lms.controller;

import com.ngodms.common.response.ApiResponse;
import com.ngodms.config.SecurityUtils;
import com.ngodms.lms.controller.docs.CourseEnrollmentControllerDocs;
import com.ngodms.lms.dto.request.EnrollmentRequest;
import com.ngodms.lms.dto.response.EnrollmentResponse;
import com.ngodms.lms.service.interfaces.CourseEnrollmentService;
import com.ngodms.user.model.User;
import com.ngodms.user.service.CurrentUserService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

/**
 * Enrollment lifecycle — enroll, complete, drop, re-enroll.
 * Swagger/OpenAPI docs live in CourseEnrollmentControllerDocs.
 */
@RestController
@RequestMapping("/api/lms/enrollments")
@RequiredArgsConstructor
public class CourseEnrollmentController implements CourseEnrollmentControllerDocs {

    private final CourseEnrollmentService enrollmentService;
    private final CurrentUserService currentUserService;

    @PreAuthorize("hasAnyRole('ADMIN','INSTRUCTOR')")
    @GetMapping("/course/{courseId}")
    public ResponseEntity<ApiResponse<List<EnrollmentResponse>>> getByCourse(@PathVariable Long courseId) {
        return ResponseEntity.ok(ApiResponse.success(enrollmentService.getEnrollmentsByCourse(courseId)));
    }

    @GetMapping("/user/{userId}")
    public ResponseEntity<ApiResponse<List<EnrollmentResponse>>> getByUser(@PathVariable Long userId) {
        if (SecurityUtils.isStudent()) requireOwnAccount(userId);
        return ResponseEntity.ok(ApiResponse.success(enrollmentService.getEnrollmentsByUser(userId)));
    }

    @GetMapping("/{id}")
    public ResponseEntity<ApiResponse<EnrollmentResponse>> getById(@PathVariable Long id) {
        EnrollmentResponse enrollment = enrollmentService.getEnrollmentById(id);
        if (SecurityUtils.isStudent()) requireOwnAccount(enrollment.getUserId());
        return ResponseEntity.ok(ApiResponse.success(enrollment));
    }

    @PostMapping
    public ResponseEntity<ApiResponse<EnrollmentResponse>> enroll(
            @Valid @RequestBody EnrollmentRequest request) {
        if (SecurityUtils.isStudent()) {
            request.setUserId(currentUserService.requireCurrentUser().getId());
        }
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(ApiResponse.success("User enrolled successfully", enrollmentService.enroll(request)));
    }

    @PreAuthorize("hasAnyRole('ADMIN','INSTRUCTOR')")
    @PatchMapping("/{id}/status")
    public ResponseEntity<ApiResponse<EnrollmentResponse>> updateStatus(
            @PathVariable Long id,
            @RequestParam String status) {
        return ResponseEntity.ok(ApiResponse.success("Status updated",
                enrollmentService.updateStatus(id, status)));
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<ApiResponse<Void>> unenroll(@PathVariable Long id) {
        if (SecurityUtils.isStudent()) {
            requireOwnAccount(enrollmentService.getEnrollmentById(id).getUserId());
        }
        enrollmentService.unenroll(id);
        return ResponseEntity.ok(ApiResponse.success("User unenrolled", null));
    }

    private void requireOwnAccount(Long targetUserId) {
        User current = currentUserService.requireCurrentUser();
        if (!current.getId().equals(targetUserId)) {
            throw new AccessDeniedException("Students can only access their own enrollments.");
        }
    }
}
