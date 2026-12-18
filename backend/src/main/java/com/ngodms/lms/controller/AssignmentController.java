package com.ngodms.lms.controller;

import com.ngodms.common.response.ApiResponse;
import com.ngodms.common.response.PagedResponse;
import com.ngodms.common.web.Paging;
import com.ngodms.config.SecurityUtils;
import com.ngodms.lms.controller.docs.AssignmentControllerDocs;
import com.ngodms.lms.dto.request.AssignmentRequest;
import com.ngodms.lms.dto.request.GradeSubmissionRequest;
import com.ngodms.lms.dto.request.SubmissionRequest;
import com.ngodms.lms.dto.response.AssignmentResponse;
import com.ngodms.lms.dto.response.SubmissionResponse;
import com.ngodms.lms.service.interfaces.AssignmentService;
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
 * Assignment CRUD and submission grading.
 * All Swagger/OpenAPI annotations are in AssignmentControllerDocs.
 */
@RestController
@RequestMapping("/api/lms/assignments")
@RequiredArgsConstructor
public class AssignmentController implements AssignmentControllerDocs {

    private static final Set<String> SORTABLE = Set.of("id", "title", "dueDate", "status", "createdAt");

    private final AssignmentService assignmentService;
    private final CurrentUserService currentUserService;

    // ── Assignment CRUD ──────────────────────────────────────

    @GetMapping("/course/{courseId}")
    public ResponseEntity<ApiResponse<PagedResponse<AssignmentResponse>>> getByCourse(
            @PathVariable Long courseId,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "20") int size,
            @RequestParam(required = false) String sort) {
        var pageable = Paging.pageable(page, size, sort, SORTABLE);
        return ResponseEntity.ok(ApiResponse.success(
                assignmentService.getAssignmentsByCourse(courseId, pageable)));
    }

    @GetMapping("/{id}")
    public ResponseEntity<ApiResponse<AssignmentResponse>> getById(@PathVariable Long id) {
        return ResponseEntity.ok(ApiResponse.success(assignmentService.getAssignmentById(id)));
    }

    @PreAuthorize("hasAnyRole('ADMIN','INSTRUCTOR')")
    @PostMapping
    public ResponseEntity<ApiResponse<AssignmentResponse>> create(
            @Valid @RequestBody AssignmentRequest request) {
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(ApiResponse.success("Assignment created",
                        assignmentService.createAssignment(request)));
    }

    @PreAuthorize("hasAnyRole('ADMIN','INSTRUCTOR')")
    @PutMapping("/{id}")
    public ResponseEntity<ApiResponse<AssignmentResponse>> update(
            @PathVariable Long id,
            @Valid @RequestBody AssignmentRequest request) {
        return ResponseEntity.ok(ApiResponse.success("Assignment updated",
                assignmentService.updateAssignment(id, request)));
    }

    @PreAuthorize("hasAnyRole('ADMIN','INSTRUCTOR')")
    @DeleteMapping("/{id}")
    public ResponseEntity<ApiResponse<Void>> delete(@PathVariable Long id) {
        assignmentService.deleteAssignment(id);
        return ResponseEntity.ok(ApiResponse.success("Assignment deleted", null));
    }

    // ── Submissions ──────────────────────────────────────────

    @PostMapping("/{assignmentId}/submit")
    public ResponseEntity<ApiResponse<SubmissionResponse>> submit(
            @PathVariable Long assignmentId,
            @RequestBody SubmissionRequest request) {
        User student = currentUserService.requireCurrentUser();
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(ApiResponse.success("Submission received",
                        assignmentService.submit(assignmentId, student.getId(), request)));
    }

    @PreAuthorize("hasAnyRole('ADMIN','INSTRUCTOR')")
    @GetMapping("/{assignmentId}/submissions")
    public ResponseEntity<ApiResponse<List<SubmissionResponse>>> getSubmissions(
            @PathVariable Long assignmentId) {
        return ResponseEntity.ok(ApiResponse.success(
                assignmentService.getSubmissionsByAssignment(assignmentId)));
    }

    @GetMapping("/{assignmentId}/my-submission")
    public ResponseEntity<ApiResponse<SubmissionResponse>> getMySubmission(
            @PathVariable Long assignmentId) {
        User student = currentUserService.requireCurrentUser();
        return ResponseEntity.ok(ApiResponse.success(
                assignmentService.getMySubmission(assignmentId, student.getId())));
    }

    @GetMapping("/submissions/student/{studentId}")
    public ResponseEntity<ApiResponse<List<SubmissionResponse>>> getByStudent(
            @PathVariable Long studentId) {
        if (SecurityUtils.isStudent()) {
            User current = currentUserService.requireCurrentUser();
            if (!current.getId().equals(studentId)) {
                throw new AccessDeniedException("Students can only view their own submissions.");
            }
        }
        return ResponseEntity.ok(ApiResponse.success(
                assignmentService.getSubmissionsByStudent(studentId)));
    }

    @PreAuthorize("hasAnyRole('ADMIN','INSTRUCTOR')")
    @PutMapping("/submissions/{submissionId}/grade")
    public ResponseEntity<ApiResponse<SubmissionResponse>> grade(
            @PathVariable Long submissionId,
            @Valid @RequestBody GradeSubmissionRequest request) {
        User grader = currentUserService.requireCurrentUser();
        return ResponseEntity.ok(ApiResponse.success("Submission graded",
                assignmentService.grade(submissionId, grader.getId(), request)));
    }
}
