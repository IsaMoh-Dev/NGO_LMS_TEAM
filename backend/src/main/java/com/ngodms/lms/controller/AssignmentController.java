package com.ngodms.lms.controller;

import com.ngodms.common.response.ApiResponse;
import com.ngodms.common.response.PagedResponse;
import com.ngodms.common.web.Paging;
import com.ngodms.config.SecurityUtils;
import com.ngodms.lms.dto.request.AssignmentRequest;
import com.ngodms.lms.dto.request.GradeSubmissionRequest;
import com.ngodms.lms.dto.request.SubmissionRequest;
import com.ngodms.lms.dto.response.AssignmentResponse;
import com.ngodms.lms.dto.response.SubmissionResponse;
import com.ngodms.lms.service.interfaces.AssignmentService;
import com.ngodms.user.model.User;
import com.ngodms.user.service.CurrentUserService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import io.swagger.v3.oas.annotations.tags.Tag;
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
 * Assignments and submission grading. Assignments are created/edited by staff;
 * enrolled students submit their work. Staff see all submissions; students see
 * only their own.
 */
@Tag(name = "Assignments", description = "Assignment lifecycle, student submissions and staff grading.")
@SecurityRequirement(name = "bearerAuth")
@RestController
@RequestMapping("/api/lms/assignments")
@RequiredArgsConstructor
public class AssignmentController {

    private static final Set<String> SORTABLE = Set.of("id", "title", "dueDate", "status", "createdAt");

    private final AssignmentService assignmentService;
    private final CurrentUserService currentUserService;

    // ── Assignment CRUD ──────────────────────────────────────

    @Operation(summary = "List a course's assignments, paged")
    @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "200", description = "Paged assignment list")
    @GetMapping("/course/{courseId}")
    public ResponseEntity<ApiResponse<PagedResponse<AssignmentResponse>>> getByCourse(
            @PathVariable Long courseId,
            @Parameter(description = "Zero-based page index") @RequestParam(defaultValue = "0") int page,
            @Parameter(description = "Page size, capped at 200") @RequestParam(defaultValue = "20") int size,
            @Parameter(description = "Sort as 'property,asc|desc'") @RequestParam(required = false) String sort) {
        var pageable = Paging.pageable(page, size, sort, SORTABLE);
        return ResponseEntity.ok(ApiResponse.success(
                assignmentService.getAssignmentsByCourse(courseId, pageable)));
    }

    @Operation(summary = "Fetch one assignment by id")
    @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "200", description = "Assignment found")
    @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "404", description = "No assignment with that id")
    @GetMapping("/{id}")
    public ResponseEntity<ApiResponse<AssignmentResponse>> getById(@PathVariable Long id) {
        return ResponseEntity.ok(ApiResponse.success(assignmentService.getAssignmentById(id)));
    }

    @Operation(summary = "Create an assignment (staff only)")
    @ApiResponses({
            @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "201", description = "Assignment created"),
            @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "400", description = "Validation failed or unknown course")
    })
    @PreAuthorize("hasAnyRole('ADMIN','INSTRUCTOR')")
    @PostMapping
    public ResponseEntity<ApiResponse<AssignmentResponse>> create(
            @Valid @RequestBody AssignmentRequest request) {
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(ApiResponse.success("Assignment created",
                        assignmentService.createAssignment(request)));
    }

    @Operation(summary = "Update an assignment (staff only)")
    @ApiResponses({
            @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "200", description = "Assignment updated"),
            @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "404", description = "No assignment with that id")
    })
    @PreAuthorize("hasAnyRole('ADMIN','INSTRUCTOR')")
    @PutMapping("/{id}")
    public ResponseEntity<ApiResponse<AssignmentResponse>> update(
            @PathVariable Long id,
            @Valid @RequestBody AssignmentRequest request) {
        return ResponseEntity.ok(ApiResponse.success("Assignment updated",
                assignmentService.updateAssignment(id, request)));
    }

    @Operation(summary = "Delete an assignment and all its submissions (staff only)")
    @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "200", description = "Assignment deleted")
    @PreAuthorize("hasAnyRole('ADMIN','INSTRUCTOR')")
    @DeleteMapping("/{id}")
    public ResponseEntity<ApiResponse<Void>> delete(@PathVariable Long id) {
        assignmentService.deleteAssignment(id);
        return ResponseEntity.ok(ApiResponse.success("Assignment deleted", null));
    }

    // ── Submissions ──────────────────────────────────────────

    @Operation(summary = "Submit or re-submit an answer",
            description = "Students always submit as themselves; re-submission updates the existing row. "
                    + "Submission is blocked after the due date or when the assignment is CLOSED/ARCHIVED.")
    @ApiResponses({
            @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "201", description = "Submitted"),
            @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "400", description = "No content, past deadline or assignment closed")
    })
    @PostMapping("/{assignmentId}/submit")
    public ResponseEntity<ApiResponse<SubmissionResponse>> submit(
            @PathVariable Long assignmentId,
            @RequestBody SubmissionRequest request) {
        User student = currentUserService.requireCurrentUser();
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(ApiResponse.success("Submission received",
                        assignmentService.submit(assignmentId, student.getId(), request)));
    }

    @Operation(summary = "List all submissions for an assignment (staff only)")
    @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "200", description = "Submission list")
    @PreAuthorize("hasAnyRole('ADMIN','INSTRUCTOR')")
    @GetMapping("/{assignmentId}/submissions")
    public ResponseEntity<ApiResponse<List<SubmissionResponse>>> getSubmissions(
            @PathVariable Long assignmentId) {
        return ResponseEntity.ok(ApiResponse.success(
                assignmentService.getSubmissionsByAssignment(assignmentId)));
    }

    @Operation(summary = "The caller's own submission for one assignment")
    @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "200", description = "Submission found")
    @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "404", description = "No submission yet")
    @GetMapping("/{assignmentId}/my-submission")
    public ResponseEntity<ApiResponse<SubmissionResponse>> getMySubmission(
            @PathVariable Long assignmentId) {
        User student = currentUserService.requireCurrentUser();
        return ResponseEntity.ok(ApiResponse.success(
                assignmentService.getMySubmission(assignmentId, student.getId())));
    }

    @Operation(summary = "List one student's submissions across all assignments",
            description = "Students may only list their own history.")
    @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "200", description = "Submission list")
    @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "403", description = "Student reading another student's submissions")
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

    @Operation(summary = "Grade a submission (staff only)",
            description = "Score must not exceed the assignment's maxScore. "
                    + "The submission status moves to GRADED.")
    @ApiResponses({
            @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "200", description = "Graded"),
            @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "400", description = "Score exceeds maxScore"),
            @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "404", description = "No submission with that id")
    })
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
