package com.ngodms.lms.controller.docs;

import com.ngodms.common.response.ApiResponse;
import com.ngodms.common.response.PagedResponse;
import com.ngodms.lms.dto.request.AssignmentRequest;
import com.ngodms.lms.dto.request.GradeSubmissionRequest;
import com.ngodms.lms.dto.request.SubmissionRequest;
import com.ngodms.lms.dto.response.AssignmentResponse;
import com.ngodms.lms.dto.response.SubmissionResponse;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestParam;

import java.util.List;

/**
 * All Swagger/OpenAPI documentation for AssignmentController lives here.
 * The controller stays clean — it simply implements this interface.
 */
@Tag(name = "Assignments", description = "Assignment lifecycle, student submissions and staff grading.")
@SecurityRequirement(name = "bearerAuth")
public interface AssignmentControllerDocs {

    @Operation(summary = "List a course's assignments, paged")
    @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "200", description = "Paged assignment list")
    ResponseEntity<ApiResponse<PagedResponse<AssignmentResponse>>> getByCourse(
            @PathVariable Long courseId,
            @Parameter(description = "Zero-based page index") @RequestParam(defaultValue = "0") int page,
            @Parameter(description = "Page size, capped at 200") @RequestParam(defaultValue = "20") int size,
            @Parameter(description = "Sort as 'property,asc|desc'") @RequestParam(required = false) String sort);

    @Operation(summary = "Fetch one assignment by id")
    @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "200", description = "Assignment found")
    @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "404", description = "No assignment with that id")
    ResponseEntity<ApiResponse<AssignmentResponse>> getById(@PathVariable Long id);

    @Operation(summary = "Create an assignment (staff only)")
    @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "201", description = "Assignment created")
    @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "400", description = "Validation failed or unknown course")
    ResponseEntity<ApiResponse<AssignmentResponse>> create(@RequestBody AssignmentRequest request);

    @Operation(summary = "Update an assignment (staff only)")
    @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "200", description = "Assignment updated")
    @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "404", description = "No assignment with that id")
    ResponseEntity<ApiResponse<AssignmentResponse>> update(
            @PathVariable Long id, @RequestBody AssignmentRequest request);

    @Operation(summary = "Delete an assignment and all its submissions (staff only)")
    @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "200", description = "Assignment deleted")
    ResponseEntity<ApiResponse<Void>> delete(@PathVariable Long id);

    @Operation(summary = "Submit or re-submit an answer",
            description = "Students always submit as themselves. Blocked after due date or when CLOSED/ARCHIVED.")
    @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "201", description = "Submitted")
    @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "400", description = "No content, past deadline or assignment closed")
    ResponseEntity<ApiResponse<SubmissionResponse>> submit(
            @PathVariable Long assignmentId, @RequestBody SubmissionRequest request);

    @Operation(summary = "List all submissions for an assignment (staff only)")
    @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "200", description = "Submission list")
    ResponseEntity<ApiResponse<List<SubmissionResponse>>> getSubmissions(@PathVariable Long assignmentId);

    @Operation(summary = "The caller's own submission for one assignment")
    @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "200", description = "Submission found")
    @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "404", description = "No submission yet")
    ResponseEntity<ApiResponse<SubmissionResponse>> getMySubmission(@PathVariable Long assignmentId);

    @Operation(summary = "List one student's submissions across all assignments",
            description = "Students may only list their own history.")
    @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "200", description = "Submission list")
    @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "403", description = "Student reading another student's submissions")
    ResponseEntity<ApiResponse<List<SubmissionResponse>>> getByStudent(@PathVariable Long studentId);

    @Operation(summary = "Grade a submission (staff only)",
            description = "Score must not exceed the assignment's maxScore. Status moves to GRADED.")
    @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "200", description = "Graded")
    @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "400", description = "Score exceeds maxScore")
    @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "404", description = "No submission with that id")
    ResponseEntity<ApiResponse<SubmissionResponse>> grade(
            @PathVariable Long submissionId, @RequestBody GradeSubmissionRequest request);
}
