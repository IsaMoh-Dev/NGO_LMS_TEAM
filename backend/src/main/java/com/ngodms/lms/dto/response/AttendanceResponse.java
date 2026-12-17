package com.ngodms.lms.dto.response;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

import java.time.LocalDate;
import java.time.LocalDateTime;

@Data
@Schema(description = "Attendance record projection.")
public class AttendanceResponse {

    @Schema(description = "Record id")
    private Long id;

    @Schema(description = "Course id")
    private Long courseId;

    @Schema(description = "Course title")
    private String courseTitle;

    @Schema(description = "Learner account id")
    private Long userId;

    @Schema(description = "Learner display name")
    private String userName;

    @Schema(description = "Session date")
    private LocalDate sessionDate;

    @Schema(description = "PRESENT, ABSENT, LATE or EXCUSED")
    private String status;

    @Schema(description = "Record creation timestamp")
    private LocalDateTime createdAt;

    @Schema(description = "Record last-update timestamp")
    private LocalDateTime updatedAt;
}
