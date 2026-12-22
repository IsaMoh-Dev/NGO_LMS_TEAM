package com.ngodms.lms.controller.docs;

import com.ngodms.common.response.ApiResponse;
import com.ngodms.common.response.PagedResponse;
import com.ngodms.lms.dto.request.AssignmentRequest;
import com.ngodms.lms.dto.request.GradeSubmissionRequest;
import com.ngodms.lms.dto.request.SubmissionRequest;
import com.ngodms.lms.dto.response.AssignmentResponse;
import com.ngodms.lms.dto.response.SubmissionResponse;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import io.swagger.v3.oas.annotations.Parameter;
import org.springframework.core.io.Resource;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.multipart.MultipartFile;

import java.util.List;

/** Swagger docs for AssignmentController. interface holds ONLY the
 *  @Operation/@ApiResponse annotations; the controller implements it and
 *  springdoc reads them from the inherited methods, keeping business code
 *  clean. Tag + security scheme live in SwaggerConfig. */
@Tag(name = "Assignments")
public interface AssignmentControllerDocs {

    @Operation(summary = "List a course's assignments — paged")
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
    ResponseEntity<ApiResponse<AssignmentResponse>> create(@RequestBody AssignmentRequest request);

    @Operation(summary = "Update an assignment (staff only)")
    @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "200", description = "Assignment updated")
    ResponseEntity<ApiResponse<AssignmentResponse>> update(@PathVariable Long id, @RequestBody AssignmentRequest request);

    @Operation(summary = "Delete an assignment and all submissions (staff only)")
    @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "200", description = "Assignment deleted")
    ResponseEntity<ApiResponse<Void>> delete(@PathVariable Long id);

    @Operation(summary = "Submit or re-submit an answer — blocked past due date or when CLOSED/ARCHIVED")
    @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "201", description = "Submitted")
    @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "400", description = "No content, past deadline or assignment closed")
    ResponseEntity<ApiResponse<SubmissionResponse>> submit(@PathVariable Long assignmentId, @RequestBody SubmissionRequest request);

    @Operation(summary = "List all submissions for an assignment (staff only)")
    @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "200", description = "Submission list")
    ResponseEntity<ApiResponse<List<SubmissionResponse>>> getSubmissions(@PathVariable Long assignmentId);

    @Operation(summary = "The caller's own submission for one assignment")
    @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "200", description = "Submission found")
    @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "404", description = "No submission yet")
    ResponseEntity<ApiResponse<SubmissionResponse>> getMySubmission(@PathVariable Long assignmentId);

    @Operation(summary = "List one student's submissions — students see own only")
    @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "200", description = "Submission list")
    ResponseEntity<ApiResponse<List<SubmissionResponse>>> getByStudent(@PathVariable Long studentId);

    @Operation(summary = "Grade a submission (staff only) — score must not exceed assignment maxScore")
    @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "200", description = "Graded")
    @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "400", description = "Score exceeds maxScore")
    ResponseEntity<ApiResponse<SubmissionResponse>> grade(@PathVariable Long submissionId, @RequestBody GradeSubmissionRequest request);

    @Operation(summary = "Upload a file as a submission (multipart/form-data)")
    @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "201", description = "File submitted")
    @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "400", description = "Past deadline, assignment closed or bad file type")
    ResponseEntity<ApiResponse<SubmissionResponse>> submitFile(
            @PathVariable Long assignmentId,
            @RequestParam("file") MultipartFile file);

    @Operation(summary = "Download a submission file by its stored name")
    @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "200", description = "File bytes")
    @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "404", description = "File not found")
    ResponseEntity<Resource> downloadSubmissionFile(@PathVariable String storedName);
}
