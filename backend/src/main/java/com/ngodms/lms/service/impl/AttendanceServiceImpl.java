package com.ngodms.lms.service.impl;

import com.ngodms.common.exception.BadRequestException;
import com.ngodms.common.exception.ResourceNotFoundException;
import com.ngodms.lms.dto.request.AttendanceRequest;
import com.ngodms.lms.dto.response.AttendanceResponse;
import com.ngodms.lms.model.Attendance;
import com.ngodms.lms.model.Course;
import com.ngodms.lms.repository.AttendanceRepository;
import com.ngodms.lms.repository.CourseEnrollmentRepository;
import com.ngodms.lms.service.interfaces.AttendanceService;
import com.ngodms.lms.service.interfaces.CourseService;
import com.ngodms.user.model.User;
import com.ngodms.user.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.util.List;
import java.util.Locale;
import java.util.Set;

/**
 * Records and reads attendance for course sessions.
 *
 * Key behaviour — UPSERT (update-or-insert):
 *   If an attendance row for this student/course/date already exists, it is updated.
 *   If it doesn't exist, a new row is created.
 *   This means calling markAttendance twice just updates the status — no duplicates.
 *
 * Enrollment check: you can only mark attendance for a student who is enrolled.
 */
@Service
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class AttendanceServiceImpl implements AttendanceService {

    // Only these four values are valid — anything else is rejected with 400
    private static final Set<String> ALLOWED_STATUSES = Set.of("PRESENT", "ABSENT", "LATE", "EXCUSED");

    private final AttendanceRepository attendanceRepository;
    private final CourseService courseService;
    private final CourseEnrollmentRepository enrollmentRepository;
    private final UserRepository userRepository;

    @Override
    @Transactional
    public AttendanceResponse markAttendance(AttendanceRequest request) {
        String status = normalizeStatus(request.getStatus());

        Course course = courseService.findCourseOrThrow(request.getCourseId());
        User user = userRepository.findById(request.getUserId())
                .orElseThrow(() -> new ResourceNotFoundException("User", request.getUserId()));

        if (!enrollmentRepository.existsByCourseIdAndUserId(request.getCourseId(), request.getUserId())) {
            throw new BadRequestException(
                    "Attendance can only be recorded for students enrolled in the course.");
        }

        Attendance existing = attendanceRepository
                .findByCourseIdAndUserIdAndSessionDate(
                        request.getCourseId(), request.getUserId(), request.getSessionDate())
                .orElse(null);

        if (existing != null) {
            existing.setStatus(status);
            existing.setNotes(request.getNotes());
            return toResponse(attendanceRepository.save(existing));
        }

        Attendance attendance = new Attendance();
        attendance.setCourse(course);
        attendance.setUser(user);
        attendance.setSessionDate(request.getSessionDate());
        attendance.setStatus(status);
        attendance.setNotes(request.getNotes());

        try {
            return toResponse(attendanceRepository.save(attendance));
        } catch (DataIntegrityViolationException e) {
            // Concurrent mark for the same student/date: update the winner's row.
            Attendance raced = attendanceRepository
                    .findByCourseIdAndUserIdAndSessionDate(
                            request.getCourseId(), request.getUserId(), request.getSessionDate())
                    .orElseThrow(() -> new BadRequestException(
                            "Attendance could not be recorded. Please retry."));
            raced.setStatus(status);
            return toResponse(attendanceRepository.save(raced));
        }
    }

    @Override
    public List<AttendanceResponse> getAttendanceByCourse(Long courseId) {
        courseService.findCourseOrThrow(courseId);
        return attendanceRepository.findByCourseId(courseId).stream()
                .map(this::toResponse)
                .toList();
    }

    @Override
    public List<AttendanceResponse> getAttendanceByCourseAndDate(Long courseId, LocalDate sessionDate) {
        courseService.findCourseOrThrow(courseId);
        return attendanceRepository.findByCourseIdAndSessionDate(courseId, sessionDate).stream()
                .map(this::toResponse)
                .toList();
    }

    @Override
    public List<AttendanceResponse> getAttendanceByUser(Long userId) {
        return attendanceRepository.findByUserId(userId).stream()
                .map(this::toResponse)
                .toList();
    }

    @Override
    public int getAttendanceRate(Long courseId) {
        courseService.findCourseOrThrow(courseId);
        long total = attendanceRepository.countByCourseId(courseId);
        if (total == 0) {
            return 0;
        }
        long attended = attendanceRepository.countByCourseIdAndStatus(courseId, "PRESENT")
                + attendanceRepository.countByCourseIdAndStatus(courseId, "LATE");
        return (int) Math.round(attended * 100.0 / total);
    }

    private String normalizeStatus(String raw) {
        String normalized = raw == null ? "" : raw.trim().toUpperCase(Locale.ROOT);
        if (!ALLOWED_STATUSES.contains(normalized)) {
            throw new BadRequestException(
                    "Unsupported attendance status: " + raw + ". Allowed values: PRESENT, ABSENT, LATE, EXCUSED.");
        }
        return normalized;
    }

    private AttendanceResponse toResponse(Attendance a) {
        AttendanceResponse resp = new AttendanceResponse();
        resp.setId(a.getId());
        resp.setCourseId(a.getCourse().getId());
        resp.setCourseTitle(a.getCourse().getTitle());
        resp.setUserId(a.getUser().getId());
        resp.setUserName(a.getUser().getFullName());
        resp.setSessionDate(a.getSessionDate());
        resp.setStatus(a.getStatus());
        resp.setNotes(a.getNotes());
        resp.setCreatedAt(a.getCreatedAt());
        resp.setUpdatedAt(a.getUpdatedAt());
        return resp;
    }
}
