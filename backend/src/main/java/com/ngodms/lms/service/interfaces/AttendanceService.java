package com.ngodms.lms.service.interfaces;

import com.ngodms.lms.dto.request.AttendanceRequest;
import com.ngodms.lms.dto.response.AttendanceResponse;

import java.time.LocalDate;
import java.util.List;

/**
 * ATTENDANCE service contract — upsert marking plus course/date/user reads
 * and the attendance-rate percentage.
 */
public interface AttendanceService {

    /**
     * Marks or updates attendance for one student on one session date. Marking the
     * same student/date twice updates the status instead of duplicating the record.
     */
    AttendanceResponse markAttendance(AttendanceRequest request);

    List<AttendanceResponse> getAttendanceByCourse(Long courseId);

    List<AttendanceResponse> getAttendanceByCourseAndDate(Long courseId, LocalDate sessionDate);

    List<AttendanceResponse> getAttendanceByUser(Long userId);

    /**
     * Percentage of attendance records in PRESENT or LATE status for the course.
     */
    int getAttendanceRate(Long courseId);
}
