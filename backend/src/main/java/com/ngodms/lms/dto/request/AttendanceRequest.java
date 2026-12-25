package com.ngodms.lms.dto.request;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.Data;

import java.time.LocalDate;

/** Marks or updates one learner's attendance for one session date. */
@Data
public class AttendanceRequest {

    @NotNull(message = "Course ID is required")
    private Long courseId;

    /** Must be enrolled in the course. */
    @NotNull(message = "User ID is required")
    private Long userId;

    /** ISO format: yyyy-MM-dd. */
    @NotNull(message = "Session date is required")
    private LocalDate sessionDate;

    /** PRESENT, ABSENT, LATE or EXCUSED. */
    @NotBlank(message = "Attendance status is required")
    private String status;

    /** Optional instructor note, e.g. "joined online", "left early". */
    private String notes;
}
