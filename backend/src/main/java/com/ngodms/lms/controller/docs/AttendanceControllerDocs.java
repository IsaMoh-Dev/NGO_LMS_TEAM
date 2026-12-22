package com.ngodms.lms.controller.docs;

import com.ngodms.common.response.ApiResponse;
import com.ngodms.lms.dto.request.AttendanceRequest;
import com.ngodms.lms.dto.response.AttendanceResponse;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestBody;

import java.time.LocalDate;
import java.util.List;
import java.util.Map;

/** Swagger docs for AttendanceController. interface holds ONLY the
 *  @Operation/@ApiResponse annotations; the controller implements it and
 *  springdoc reads them from the inherited methods, keeping business code
 *  clean. Tag + security scheme live in SwaggerConfig. */
@Tag(name = "Attendance")
public interface AttendanceControllerDocs {

    @Operation(summary = "Mark or update attendance (staff only) — upsert per learner/course/session date")
    @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "201", description = "Attendance recorded")
    @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "400", description = "Unsupported status or learner not enrolled")
    ResponseEntity<ApiResponse<AttendanceResponse>> markAttendance(@RequestBody AttendanceRequest request);

    @Operation(summary = "List a course's full attendance history (staff only)")
    @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "200", description = "Attendance list")
    ResponseEntity<ApiResponse<List<AttendanceResponse>>> getByCourse(@PathVariable Long courseId);

    @Operation(summary = "List one session date's attendance (staff only)")
    @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "200", description = "Attendance list")
    ResponseEntity<ApiResponse<List<AttendanceResponse>>> getByCourseAndDate(
            @PathVariable Long courseId,
            @PathVariable @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate sessionDate);

    @Operation(summary = "Attendance rate for one course — PRESENT + LATE / total × 100 (staff only)")
    @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "200", description = "{attendanceRate: N}")
    ResponseEntity<ApiResponse<Map<String, Integer>>> getRate(@PathVariable Long courseId);

    @Operation(summary = "List one learner's attendance — students see own only")
    @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "200", description = "Attendance list")
    ResponseEntity<ApiResponse<List<AttendanceResponse>>> getByUser(@PathVariable Long userId);

    @Operation(summary = "The caller's own attendance history")
    @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "200", description = "Attendance list")
    ResponseEntity<ApiResponse<List<AttendanceResponse>>> getMyAttendance();
}
