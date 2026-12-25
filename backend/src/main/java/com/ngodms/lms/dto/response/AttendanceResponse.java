package com.ngodms.lms.dto.response;

import lombok.Data;

import java.time.LocalDate;
import java.time.LocalDateTime;

/** Attendance record projection. */
@Data
public class AttendanceResponse {
    private Long id;
    private Long courseId;
    private String courseTitle;
    private Long userId;
    private String userName;
    private LocalDate sessionDate;
    /** PRESENT, ABSENT, LATE or EXCUSED. */
    private String status;
    /** Optional instructor note. */
    private String notes;
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;
}
