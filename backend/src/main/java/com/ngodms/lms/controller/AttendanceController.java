package com.ngodms.lms.controller;

import com.ngodms.common.response.ApiResponse;
import com.ngodms.lms.controller.docs.AttendanceControllerDocs;
import com.ngodms.lms.dto.request.AttendanceRequest;
import com.ngodms.lms.dto.response.AttendanceResponse;
import com.ngodms.lms.service.interfaces.AttendanceService;
import com.ngodms.user.model.User;
import com.ngodms.user.service.CurrentUserService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.time.LocalDate;
import java.util.List;
import java.util.Map;

/**
 * ATTENDANCE controller — who came to which session, on which day.
 *
 * Study note: attendance follows an UPSERT pattern — marking the same
 * student + course + date twice updates the status instead of creating a
 * second row, so one student/date pair is always unique.
 * Staff record attendance; students can only READ their own records.
 * Swagger docs live in AttendanceControllerDocs.
 */
@RestController
@RequestMapping("/api/lms/attendance")
@RequiredArgsConstructor
public class AttendanceController implements AttendanceControllerDocs {

    private final AttendanceService attendanceService;
    private final CurrentUserService currentUserService;

    // Upsert mark/update for one student on one session date.
    @PreAuthorize("hasAnyRole('ADMIN','INSTRUCTOR')")
    @PostMapping
    public ResponseEntity<ApiResponse<AttendanceResponse>> markAttendance(
            @Valid @RequestBody AttendanceRequest request) {
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(ApiResponse.success("Attendance recorded",
                        attendanceService.markAttendance(request)));
    }

    // ── Staff reads ──────────────────────────────────────────

    @PreAuthorize("hasAnyRole('ADMIN','INSTRUCTOR')")
    @GetMapping("/course/{courseId}")
    public ResponseEntity<ApiResponse<List<AttendanceResponse>>> getByCourse(
            @PathVariable Long courseId) {
        return ResponseEntity.ok(ApiResponse.success(
                attendanceService.getAttendanceByCourse(courseId)));
    }

    // @DateTimeFormat(ISO.DATE) parses path dates like 2026-01-15 into LocalDate.
    @PreAuthorize("hasAnyRole('ADMIN','INSTRUCTOR')")
    @GetMapping("/course/{courseId}/date/{sessionDate}")
    public ResponseEntity<ApiResponse<List<AttendanceResponse>>> getByCourseAndDate(
            @PathVariable Long courseId,
            @PathVariable @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate sessionDate) {
        return ResponseEntity.ok(ApiResponse.success(
                attendanceService.getAttendanceByCourseAndDate(courseId, sessionDate)));
    }

    // Simple math endpoint: (PRESENT + LATE) / total records * 100.
    @PreAuthorize("hasAnyRole('ADMIN','INSTRUCTOR')")
    @GetMapping("/course/{courseId}/rate")
    public ResponseEntity<ApiResponse<Map<String, Integer>>> getRate(@PathVariable Long courseId) {
        return ResponseEntity.ok(ApiResponse.success(
                Map.of("attendanceRate", attendanceService.getAttendanceRate(courseId))));
    }

    // ── Student reads ────────────────────────────────────────

    // Any user's attendance — blocked for students unless it is their own id.
    @GetMapping("/user/{userId}")
    public ResponseEntity<ApiResponse<List<AttendanceResponse>>> getByUser(@PathVariable Long userId) {
        currentUserService.requireOwnAccountOrStaff(userId, "attendance records");
        return ResponseEntity.ok(ApiResponse.success(
                attendanceService.getAttendanceByUser(userId)));
    }

    // Shortcut: "my attendance" resolves the caller from the token directly.
    @GetMapping("/my")
    public ResponseEntity<ApiResponse<List<AttendanceResponse>>> getMyAttendance() {
        User current = currentUserService.requireCurrentUser();
        return ResponseEntity.ok(ApiResponse.success(
                attendanceService.getAttendanceByUser(current.getId())));
    }
}
