package com.ngodms.lms.controller;

import com.ngodms.common.response.ApiResponse;
import com.ngodms.config.SecurityUtils;
import com.ngodms.lms.dto.request.AttendanceRequest;
import com.ngodms.lms.dto.response.AttendanceResponse;
import com.ngodms.lms.service.interfaces.AttendanceService;
import com.ngodms.user.model.User;
import com.ngodms.user.service.CurrentUserService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDate;
import java.util.List;
import java.util.Map;

/**
 * Attendance endpoints. Recording and roster browsing are staff-only; learners may
 * read their own attendance history (via /my or /user/{own id}) and nothing else.
 */
@Tag(name = "Attendance", description = "Session-by-session attendance records and course attendance rates.")
@SecurityRequirement(name = "bearerAuth")
@RestController
@RequestMapping("/api/lms/attendance")
@RequiredArgsConstructor
public class AttendanceController {

    private final AttendanceService attendanceService;
    private final CurrentUserService currentUserService;

    /**
     * Marks or updates one student's attendance for a session date. Staff only;
     * students never record attendance for themselves.
     */
    @Operation(summary = "Mark or update one learner's attendance (staff only)",
            description = "One record per learner, course and session date: repeated calls update the "
                    + "status instead of duplicating. The learner must be enrolled in the course.")
    @ApiResponses({
            @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "201", description = "Attendance recorded"),
            @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "400", description = "Unsupported status or learner not enrolled")
    })
    @PostMapping
    @PreAuthorize("hasAnyRole('ADMIN','INSTRUCTOR')")
    public ResponseEntity<ApiResponse<AttendanceResponse>> markAttendance(
            @Valid @RequestBody AttendanceRequest request) {
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(ApiResponse.success("Attendance recorded", attendanceService.markAttendance(request)));
    }

    @Operation(summary = "List a course's full attendance history (staff only)")
    @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "200", description = "Attendance list")
    @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "403", description = "Not a staff token")
    @GetMapping("/course/{courseId}")
    @PreAuthorize("hasAnyRole('ADMIN','INSTRUCTOR')")
    public ResponseEntity<ApiResponse<List<AttendanceResponse>>> getByCourse(@PathVariable Long courseId) {
        return ResponseEntity.ok(ApiResponse.success(attendanceService.getAttendanceByCourse(courseId)));
    }

    @Operation(summary = "List one session date's attendance (staff only)")
    @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "200", description = "Attendance list")
    @GetMapping("/course/{courseId}/date/{sessionDate}")
    @PreAuthorize("hasAnyRole('ADMIN','INSTRUCTOR')")
    public ResponseEntity<ApiResponse<List<AttendanceResponse>>> getByCourseAndDate(
            @PathVariable Long courseId,
            @PathVariable @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate sessionDate) {
        return ResponseEntity.ok(ApiResponse.success(
                attendanceService.getAttendanceByCourseAndDate(courseId, sessionDate)));
    }

    /**
     * Attendance summary for a course: record totals, attended totals and the rate.
     */
    @Operation(summary = "Attendance rate for one course (staff only)",
            description = "Percentage of that course's records in PRESENT or LATE status.")
    @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "200", description = "Rate object {attendanceRate}")
    @GetMapping("/course/{courseId}/rate")
    @PreAuthorize("hasAnyRole('ADMIN','INSTRUCTOR')")
    public ResponseEntity<ApiResponse<Map<String, Integer>>> getRate(@PathVariable Long courseId) {
        return ResponseEntity.ok(ApiResponse.success(
                Map.of("attendanceRate", attendanceService.getAttendanceRate(courseId))));
    }

    /**
     * Students may only browse their own attendance records; staff may inspect any user.
     */
    @Operation(summary = "List one learner's attendance",
            description = "Students may only read their own records.")
    @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "200", description = "Attendance list")
    @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "403", description = "Student token reading another learner's records")
    @GetMapping("/user/{userId}")
    public ResponseEntity<ApiResponse<List<AttendanceResponse>>> getByUser(@PathVariable Long userId) {
        if (SecurityUtils.isStudent()) {
            requireOwnAccount(userId);
        }
        return ResponseEntity.ok(ApiResponse.success(attendanceService.getAttendanceByUser(userId)));
    }

    /**
     * The authenticated caller's own attendance history.
     */
    @Operation(summary = "The caller's own attendance history")
    @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "200", description = "Attendance list")
    @GetMapping("/my")
    public ResponseEntity<ApiResponse<List<AttendanceResponse>>> getMyAttendance() {
        User current = currentUserService.requireCurrentUser();
        return ResponseEntity.ok(ApiResponse.success(attendanceService.getAttendanceByUser(current.getId())));
    }

    private void requireOwnAccount(Long targetUserId) {
        User current = currentUserService.requireCurrentUser();
        if (!current.getId().equals(targetUserId)) {
            throw new AccessDeniedException("Students can only view their own attendance records.");
        }
    }
}
