package com.ngodms.lms.controller;

import com.ngodms.common.response.ApiResponse;
import com.ngodms.config.SecurityUtils;
import com.ngodms.lms.dto.request.EnrollmentRequest;
import com.ngodms.lms.dto.response.EnrollmentResponse;
import com.ngodms.lms.service.interfaces.CourseEnrollmentService;
import com.ngodms.user.model.User;
import com.ngodms.user.service.CurrentUserService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.List;

/**
 * Enrollment endpoints. Students may enroll/unenroll themselves and browse only
 * their own enrollments; staff may act on any learner's enrollment and move its
 * status through ENROLLED -> COMPLETED / DROPPED.
 */
@Tag(name = "Enrollments", description = "Course enrollment lifecycle: enroll, complete, drop, re-enroll.")
@RestController
@RequestMapping("/api/lms/enrollments")
@RequiredArgsConstructor
public class CourseEnrollmentController {

    private final CourseEnrollmentService enrollmentService;
    private final CurrentUserService currentUserService;

    @Operation(summary = "List a course's enrollments (staff only)")
    @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "200", description = "Enrollment list")
    @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "403", description = "Not a staff token")
    @GetMapping("/course/{courseId}")
    @PreAuthorize("hasAnyRole('ADMIN','INSTRUCTOR')")
    public ResponseEntity<ApiResponse<List<EnrollmentResponse>>> getByCourse(@PathVariable Long courseId) {
        return ResponseEntity.ok(ApiResponse.success(enrollmentService.getEnrollmentsByCourse(courseId)));
    }

    @Operation(summary = "List a learner's enrollments",
            description = "Students receive their own records only; staff may query any learner.")
    @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "200", description = "Enrollment list")
    @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "403", description = "Student token requesting another learner's data")
    @GetMapping("/user/{userId}")
    public ResponseEntity<ApiResponse<List<EnrollmentResponse>>> getByUser(@PathVariable Long userId) {
        if (SecurityUtils.isStudent()) {
            requireOwnAccount(userId);
        }
        return ResponseEntity.ok(ApiResponse.success(enrollmentService.getEnrollmentsByUser(userId)));
    }

    @Operation(summary = "Fetch one enrollment",
            description = "Students may only read their own enrollment records.")
    @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "200", description = "Enrollment found")
    @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "403", description = "Student token reading another learner's enrollment")
    @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "404", description = "No enrollment with that id")
    @GetMapping("/{id}")
    public ResponseEntity<ApiResponse<EnrollmentResponse>> getById(@PathVariable Long id) {
        EnrollmentResponse enrollment = enrollmentService.getEnrollmentById(id);
        if (SecurityUtils.isStudent()) {
            requireOwnAccount(enrollment.getUserId());
        }
        return ResponseEntity.ok(ApiResponse.success(enrollment));
    }

    @Operation(summary = "Enroll a learner into a course",
            description = "Students always enroll themselves (body userId is overridden); staff may "
                    + "enroll any learner. Re-enrollment after a drop reactivates the same row.")
    @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "201", description = "Enrolled")
    @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "400", description = "Already enrolled or unknown course/learner")
    @PostMapping
    public ResponseEntity<ApiResponse<EnrollmentResponse>> enroll(
            @Valid @RequestBody EnrollmentRequest request) {
        if (SecurityUtils.isStudent()) {
            User current = currentUserService.requireCurrentUser();
            request.setUserId(current.getId());
        }
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(ApiResponse.success("User enrolled successfully", enrollmentService.enroll(request)));
    }

    @Operation(summary = "Move an enrollment to a new status (staff only)",
            description = "Statuses: ENROLLED, COMPLETED, DROPPED. COMPLETED stamps the completion date.")
    @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "200", description = "Status updated")
    @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "400", description = "Unsupported status")
    @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "403", description = "Not a staff token")
    @PatchMapping("/{id}/status")
    @PreAuthorize("hasAnyRole('ADMIN','INSTRUCTOR')")
    public ResponseEntity<ApiResponse<EnrollmentResponse>> updateStatus(
            @PathVariable Long id,
            @Parameter(description = "ENROLLED, COMPLETED or DROPPED", required = true)
            @RequestParam String status) {
        return ResponseEntity.ok(ApiResponse.success("Status updated", enrollmentService.updateStatus(id, status)));
    }

    @Operation(summary = "Drop an enrollment",
            description = "Soft delete: the row is marked DROPPED so history is kept and the learner "
                    + "can re-enroll later without violating the course/learner uniqueness rule.")
    @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "200", description = "Enrollment dropped")
    @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "403", description = "Student token dropping another learner's enrollment")
    @DeleteMapping("/{id}")
    public ResponseEntity<ApiResponse<Void>> unenroll(@PathVariable Long id) {
        if (SecurityUtils.isStudent()) {
            EnrollmentResponse enrollment = enrollmentService.getEnrollmentById(id);
            requireOwnAccount(enrollment.getUserId());
        }
        enrollmentService.unenroll(id);
        return ResponseEntity.ok(ApiResponse.success("User unenrolled", null));
    }

    /** Guard used by every student-reachable route above. */
    private void requireOwnAccount(Long targetUserId) {
        User current = currentUserService.requireCurrentUser();
        if (!current.getId().equals(targetUserId)) {
            throw new AccessDeniedException("Students can only access their own enrollments.");
        }
    }
}
