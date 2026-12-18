package com.ngodms.lms.controller.docs;

import com.ngodms.common.response.ApiResponse;
import com.ngodms.lms.dto.request.AttendanceRequest;
import com.ngodms.lms.dto.response.AttendanceResponse;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestBody;

import java.time.LocalDate;
import java.util.List;
import java.util.Map;

/** All Swagger docs for AttendanceController. The controller stays clean — it implements this interface. */
@Tag(name = "Attendance",
        description = "Session-by-session attendance records and course attendance rates.")
@SecurityRequirement(name = "bearerAuth")
public interface AttendanceControllerDocs {

    @Operation(summary = "Mark or update one learner's attendance (staff only)",
            description = "One record per learner/course/session date — repeated calls update the status. "
                    + "Learner must be enrolled.")
    @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "201", description = "Attendance recorded")
    @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "400", description = "Unsupported status or learner not enrolled")
    ResponseEntity<ApiResponse<AttendanceResponse>> markAttendance(@RequestBody AttendanceRequest request);

    @Operation(summary = "List a course's full attendance history (staff only)")
    @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "200", description = "Attendance list")
    @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "403", description = "Not a staff token")
    ResponseEntity<ApiResponse<List<AttendanceResponse>>> getByCourse(@PathVariable Long courseId);

    @Operation(summary = "List one session date's attendance (staff only)")
    @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "200", description = "Attendance list")
    ResponseEntity<ApiResponse<List<AttendanceResponse>>> getByCourseAndDate(
            @PathVariable Long courseId,
            @PathVariable @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate sessionDate);

    @Operation(summary = "Attendance rate for one course (staff only)",
            description = "Percentage of records in PRESENT or LATE status.")
    @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "200", description = "Rate {attendanceRate}")
    ResponseEntity<ApiResponse<Map<String, Integer>>> getRate(@PathVariable Long courseId);

    @Operation(summary = "List one learner's attendance — students see own only")
    @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "200", description = "Attendance list")
    @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "403", description = "Student reading another learner's records")
    ResponseEntity<ApiResponse<List<AttendanceResponse>>> getByUser(@PathVariable Long userId);

    @Operation(summary = "The caller's own attendance history")
    @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "200", description = "Attendance list")
    ResponseEntity<ApiResponse<List<AttendanceResponse>>> getMyAttendance();
}
