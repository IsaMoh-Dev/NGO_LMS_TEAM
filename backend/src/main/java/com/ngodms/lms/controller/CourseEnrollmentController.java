package com.ngodms.lms.controller;

import com.ngodms.common.response.ApiResponse;
import com.ngodms.config.SecurityUtils;
import com.ngodms.lms.controller.docs.CourseEnrollmentControllerDocs;
import com.ngodms.lms.dto.request.EnrollmentRequest;
import com.ngodms.lms.dto.response.EnrollmentResponse;
import com.ngodms.lms.service.interfaces.CourseEnrollmentService;
import com.ngodms.user.service.CurrentUserService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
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
 * ENROLLMENTS controller — connects a student to a course.
 *
 * Study note: the security pattern here is "never trust the userId in the
 * request body". If a STUDENT calls enroll(), we overwrite the body's userId
 * with the id from their JWT, so they can only ever enroll themselves.
 * Staff keep full control and may enroll anyone.
 * Swagger docs live in CourseEnrollmentControllerDocs.
 */
@RestController
@RequestMapping("/api/lms/enrollments")
@RequiredArgsConstructor
public class CourseEnrollmentController implements CourseEnrollmentControllerDocs {

    private final CourseEnrollmentService enrollmentService;
    private final CurrentUserService currentUserService;

    // ── Reads ────────────────────────────────────────────────

    // Roster for one course — staff only (students must not see class lists).
    @PreAuthorize("hasAnyRole('ADMIN','INSTRUCTOR')")
    @GetMapping("/course/{courseId}")
    public ResponseEntity<ApiResponse<List<EnrollmentResponse>>> getByCourse(@PathVariable Long courseId) {
        return ResponseEntity.ok(ApiResponse.success(enrollmentService.getEnrollmentsByCourse(courseId)));
    }

    // A student's own enrollments — guard blocks students from
    // reading somebody else's list by guessing the id.
    @GetMapping("/user/{userId}")
    public ResponseEntity<ApiResponse<List<EnrollmentResponse>>> getByUser(@PathVariable Long userId) {
        currentUserService.requireOwnAccountOrStaff(userId, "enrollments");
        return ResponseEntity.ok(ApiResponse.success(enrollmentService.getEnrollmentsByUser(userId)));
    }

    // Two-step protection: load the record FIRST, then check its userId
    // belongs to the caller (or caller is staff) before returning it.
    @GetMapping("/{id}")
    public ResponseEntity<ApiResponse<EnrollmentResponse>> getById(@PathVariable Long id) {
        EnrollmentResponse enrollment = enrollmentService.getEnrollmentById(id);
        currentUserService.requireOwnAccountOrStaff(enrollment.getUserId(), "enrollments");
        return ResponseEntity.ok(ApiResponse.success(enrollment));
    }

    // ── Writes ───────────────────────────────────────────────

    // Self-enroll for students (userId forced from token), staff can enroll anyone.
    @PostMapping
    public ResponseEntity<ApiResponse<EnrollmentResponse>> enroll(
            @Valid @RequestBody EnrollmentRequest request) {
        if (SecurityUtils.isStudent()) {
            request.setUserId(currentUserService.requireCurrentUser().getId());
        }
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(ApiResponse.success("User enrolled successfully", enrollmentService.enroll(request)));
    }

    // Staff move an enrollment through its lifecycle: ACTIVE -> COMPLETED / DROPPED.
    @PreAuthorize("hasAnyRole('ADMIN','INSTRUCTOR')")
    @PatchMapping("/{id}/status")
    public ResponseEntity<ApiResponse<EnrollmentResponse>> updateStatus(
            @PathVariable Long id,
            @RequestParam String status) {
        return ResponseEntity.ok(ApiResponse.success("Status updated",
                enrollmentService.updateStatus(id, status)));
    }

    // Unenroll: owner of the record or staff. Again, ownership is checked
    // against the record's userId, not against anything the client sends.
    @DeleteMapping("/{id}")
    public ResponseEntity<ApiResponse<Void>> unenroll(@PathVariable Long id) {
        currentUserService.requireOwnAccountOrStaff(
                enrollmentService.getEnrollmentById(id).getUserId(), "enrollments");
        enrollmentService.unenroll(id);
        return ResponseEntity.ok(ApiResponse.success("User unenrolled", null));
    }
}
