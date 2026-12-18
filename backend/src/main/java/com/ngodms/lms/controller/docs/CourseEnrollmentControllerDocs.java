package com.ngodms.lms.controller.docs;

import com.ngodms.common.response.ApiResponse;
import com.ngodms.lms.dto.request.EnrollmentRequest;
import com.ngodms.lms.dto.response.EnrollmentResponse;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestParam;

import java.util.List;

/** All Swagger docs for CourseEnrollmentController. The controller stays clean — it implements this interface. */
@Tag(name = "Enrollments",
        description = "Course enrollment lifecycle: enroll, complete, drop, re-enroll.")
public interface CourseEnrollmentControllerDocs {

    @Operation(summary = "List a course's enrollments (staff only)")
    @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "200", description = "Enrollment list")
    @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "403", description = "Not a staff token")
    ResponseEntity<ApiResponse<List<EnrollmentResponse>>> getByCourse(@PathVariable Long courseId);

    @Operation(summary = "List a learner's enrollments",
            description = "Students receive their own records only; staff may query any learner.")
    @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "200", description = "Enrollment list")
    @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "403", description = "Student requesting another learner's data")
    ResponseEntity<ApiResponse<List<EnrollmentResponse>>> getByUser(@PathVariable Long userId);

    @Operation(summary = "Fetch one enrollment")
    @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "200", description = "Enrollment found")
    @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "403", description = "Student reading another learner's enrollment")
    @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "404", description = "No enrollment with that id")
    ResponseEntity<ApiResponse<EnrollmentResponse>> getById(@PathVariable Long id);

    @Operation(summary = "Enroll a learner",
            description = "Students always enroll themselves. Re-enrollment after a drop reactivates the same row.")
    @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "201", description = "Enrolled")
    @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "400", description = "Already enrolled or unknown course/learner")
    ResponseEntity<ApiResponse<EnrollmentResponse>> enroll(@RequestBody EnrollmentRequest request);

    @Operation(summary = "Move enrollment to a new status (staff only)",
            description = "Statuses: ENROLLED, COMPLETED, DROPPED. COMPLETED stamps the completion date.")
    @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "200", description = "Status updated")
    @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "400", description = "Unsupported status")
    @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "403", description = "Not a staff token")
    ResponseEntity<ApiResponse<EnrollmentResponse>> updateStatus(
            @PathVariable Long id,
            @Parameter(description = "ENROLLED, COMPLETED or DROPPED", required = true)
            @RequestParam String status);

    @Operation(summary = "Drop an enrollment",
            description = "Soft delete: row marked DROPPED so history is kept and re-enroll is possible.")
    @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "200", description = "Enrollment dropped")
    @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "403", description = "Student dropping another learner's enrollment")
    ResponseEntity<ApiResponse<Void>> unenroll(@PathVariable Long id);
}
