package com.ngodms.lms.controller;

import com.ngodms.common.response.ApiResponse;
import com.ngodms.common.response.PagedResponse;
import com.ngodms.common.web.Paging;
import com.ngodms.security.SecurityUtils;
import com.ngodms.config.swagger.AssignmentControllerDocs;
import com.ngodms.lms.dto.request.AssignmentRequest;
import com.ngodms.lms.dto.request.GradeSubmissionRequest;
import com.ngodms.lms.dto.request.SubmissionRequest;
import com.ngodms.lms.dto.response.AssignmentResponse;
import com.ngodms.lms.dto.response.MaterialFileResponse;
import com.ngodms.lms.dto.response.SubmissionResponse;
import com.ngodms.lms.service.impl.MaterialStorageService;
import com.ngodms.lms.service.interfaces.AssignmentService;
import com.ngodms.user.model.User;
import com.ngodms.user.service.CurrentUserService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.core.io.Resource;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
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
import org.springframework.web.multipart.MultipartFile;

import java.util.List;
import java.util.Set;

/**
 * ASSIGNMENTS controller — homework plus submission grading.
 *
 * two different actors use this file.
 *   - Staff: create assignments and GRADE submissions (all @PreAuthorize'd).
 *   - Students: submit their own work and read their own submissions.
 * The student id for submit/"my-submission" always comes from the JWT via
 * CurrentUserService — students can never grade or submit for someone else.
 * Swagger docs live in AssignmentControllerDocs.
 */
@RestController
@RequestMapping("/api/lms/assignments")
@RequiredArgsConstructor
public class AssignmentController implements AssignmentControllerDocs {

    // Sort whitelist (id, title, dueDate, status...).
    private static final Set<String> SORTABLE = Set.of("id", "title", "dueDate", "status", "createdAt");

    private final AssignmentService assignmentService;
    private final CurrentUserService currentUserService;
    // Reused from the materials module — same disk storage, different context.
    private final MaterialStorageService storageService;

    // Assignment CRUD is staff-only: students read, staff author.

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

    // ── Student submissions ─────────────────────────────────

    // Student submits (or re-submits) — studentId is taken from their token,
    // so the URL path never decides WHO is submitting.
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

    // "My submission" for the logged-in student — no id guessing possible.
    @GetMapping("/{assignmentId}/my-submission")
    public ResponseEntity<ApiResponse<SubmissionResponse>> getMySubmission(
            @PathVariable Long assignmentId) {
        User student = currentUserService.requireCurrentUser();
        return ResponseEntity.ok(ApiResponse.success(
                assignmentService.getMySubmission(assignmentId, student.getId())));
    }

    // Students see only their own submission list; staff see any student's.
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

    // Grading records WHO graded — grader id also comes from the token.
    @PreAuthorize("hasAnyRole('ADMIN','INSTRUCTOR')")
    @PutMapping("/submissions/{submissionId}/grade")
    public ResponseEntity<ApiResponse<SubmissionResponse>> grade(
            @PathVariable Long submissionId,
            @Valid @RequestBody GradeSubmissionRequest request) {
        User grader = currentUserService.requireCurrentUser();
        return ResponseEntity.ok(ApiResponse.success("Submission graded",
                assignmentService.grade(submissionId, grader.getId(), request)));
    }

    // ── File upload/download for submissions ─────────────────

    // Student uploads a file as their submission.
    // consumes= multipart/form-data like the material upload endpoint.
    @PostMapping(value = "/{assignmentId}/submit-file", consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
    public ResponseEntity<ApiResponse<SubmissionResponse>> submitFile(
            @PathVariable Long assignmentId,
            @RequestParam("file") MultipartFile file) {
        User student = currentUserService.requireCurrentUser();
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(ApiResponse.success("File submitted",
                        assignmentService.submitFile(assignmentId, student.getId(), file)));
    }

    // Download a submission file. Staff can download any; students only their own.
    // Ownership check: load the submission whose fileUrl matches the storedName,
    // then verify the caller is the student who submitted it (or staff).
    @GetMapping("/submissions/files/{storedName}")
    public ResponseEntity<Resource> downloadSubmissionFile(
            @PathVariable String storedName) {
        // Students: only allow download if the file belongs to their own submission.
        if (SecurityUtils.isStudent()) {
            User current = currentUserService.requireCurrentUser();
            // Find the submission that owns this file by matching fileUrl suffix.
            boolean owns = assignmentService.getSubmissionsByStudent(current.getId())
                    .stream()
                    .anyMatch(s -> s.getFileUrl() != null
                            && s.getFileUrl().endsWith("/" + storedName));
            if (!owns) {
                throw new org.springframework.security.access.AccessDeniedException(
                        "You can only download your own submission files.");
            }
        }
        Resource resource = storageService.load(storedName);
        return ResponseEntity.ok()
                .contentType(MediaType.APPLICATION_OCTET_STREAM)
                .header(HttpHeaders.CONTENT_DISPOSITION,
                        "attachment; filename=\"" + storedName + "\"")
                .body(resource);
    }
}
