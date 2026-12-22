package com.ngodms.lms.controller.docs;

import com.ngodms.common.response.ApiResponse;
import com.ngodms.lms.dto.request.EnrollmentRequest;
import com.ngodms.lms.dto.response.EnrollmentResponse;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import io.swagger.v3.oas.annotations.Parameter;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestParam;

import java.util.List;

/** Swagger docs for CourseEnrollmentController. interface holds ONLY the
 *  @Operation/@ApiResponse annotations; the controller implements it and
 *  springdoc reads them from the inherited methods, keeping business code
 *  clean. Tag + security scheme live in SwaggerConfig. */
@Tag(name = "Enrollments")
public interface CourseEnrollmentControllerDocs {

    @Operation(summary = "List a course's enrollments (staff only)")
    @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "200", description = "Enrollment list")
    ResponseEntity<ApiResponse<List<EnrollmentResponse>>> getByCourse(@PathVariable Long courseId);

    @Operation(summary = "List a learner's enrollments — students see own only")
    @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "200", description = "Enrollment list")
    ResponseEntity<ApiResponse<List<EnrollmentResponse>>> getByUser(@PathVariable Long userId);

    @Operation(summary = "Fetch one enrollment")
    @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "200", description = "Enrollment found")
    @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "404", description = "No enrollment with that id")
    ResponseEntity<ApiResponse<EnrollmentResponse>> getById(@PathVariable Long id);

    @Operation(summary = "Enroll a learner — students always enroll themselves; re-enroll after drop reactivates the row")
    @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "201", description = "Enrolled")
    @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "400", description = "Already enrolled or unknown course/learner")
    ResponseEntity<ApiResponse<EnrollmentResponse>> enroll(@RequestBody EnrollmentRequest request);

    @Operation(summary = "Move enrollment to ENROLLED, COMPLETED or DROPPED (staff only)")
    @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "200", description = "Status updated")
    @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "400", description = "Unsupported status")
    ResponseEntity<ApiResponse<EnrollmentResponse>> updateStatus(
            @PathVariable Long id,
            @Parameter(description = "ENROLLED, COMPLETED or DROPPED", required = true) @RequestParam String status);

    @Operation(summary = "Drop an enrollment — soft delete, history is kept")
    @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "200", description = "Enrollment dropped")
    ResponseEntity<ApiResponse<Void>> unenroll(@PathVariable Long id);
}
