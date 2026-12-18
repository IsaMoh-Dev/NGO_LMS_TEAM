package com.ngodms.lms.controller;

import com.ngodms.common.response.ApiResponse;
import com.ngodms.config.SecurityUtils;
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
import org.springframework.security.access.AccessDeniedException;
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
 * Session attendance recording and history.
 * Swagger/OpenAPI docs live in AttendanceControllerDocs.
 */
@RestController
@RequestMapping("/api/lms/attendance")
@RequiredArgsConstructor
public class AttendanceController implements AttendanceControllerDocs {

    private final AttendanceService attendanceService;
    private final CurrentUserService currentUserService;

    @PreAuthorize("hasAnyRole('ADMIN','INSTRUCTOR')")
    @PostMapping
    public ResponseEntity<ApiResponse<AttendanceResponse>> markAttendance(
            @Valid @RequestBody AttendanceRequest request) {
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(ApiResponse.success("Attendance recorded",
                        attendanceService.markAttendance(request)));
    }

    @PreAuthorize("hasAnyRole('ADMIN','INSTRUCTOR')")
    @GetMapping("/course/{courseId}")
    public ResponseEntity<ApiResponse<List<AttendanceResponse>>> getByCourse(
            @PathVariable Long courseId) {
        return ResponseEntity.ok(ApiResponse.success(
                attendanceService.getAttendanceByCourse(courseId)));
    }

    @PreAuthorize("hasAnyRole('ADMIN','INSTRUCTOR')")
    @GetMapping("/course/{courseId}/date/{sessionDate}")
    public ResponseEntity<ApiResponse<List<AttendanceResponse>>> getByCourseAndDate(
            @PathVariable Long courseId,
            @PathVariable @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate sessionDate) {
        return ResponseEntity.ok(ApiResponse.success(
                attendanceService.getAttendanceByCourseAndDate(courseId, sessionDate)));
    }

    @PreAuthorize("hasAnyRole('ADMIN','INSTRUCTOR')")
    @GetMapping("/course/{courseId}/rate")
    public ResponseEntity<ApiResponse<Map<String, Integer>>> getRate(@PathVariable Long courseId) {
        return ResponseEntity.ok(ApiResponse.success(
                Map.of("attendanceRate", attendanceService.getAttendanceRate(courseId))));
    }

    @GetMapping("/user/{userId}")
    public ResponseEntity<ApiResponse<List<AttendanceResponse>>> getByUser(@PathVariable Long userId) {
        if (SecurityUtils.isStudent()) requireOwnAccount(userId);
        return ResponseEntity.ok(ApiResponse.success(
                attendanceService.getAttendanceByUser(userId)));
    }

    @GetMapping("/my")
    public ResponseEntity<ApiResponse<List<AttendanceResponse>>> getMyAttendance() {
        User current = currentUserService.requireCurrentUser();
        return ResponseEntity.ok(ApiResponse.success(
                attendanceService.getAttendanceByUser(current.getId())));
    }

    private void requireOwnAccount(Long targetUserId) {
        User current = currentUserService.requireCurrentUser();
        if (!current.getId().equals(targetUserId)) {
            throw new AccessDeniedException("Students can only view their own attendance records.");
        }
    }
}
