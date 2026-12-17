package com.ngodms.lms.dto.response;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

import java.math.BigDecimal;
import java.time.LocalDateTime;

@Data
@Schema(description = "Assignment projection.")
public class AssignmentResponse {
    @Schema(description = "Assignment id") private Long id;
    @Schema(description = "Course id") private Long courseId;
    @Schema(description = "Course title") private String courseTitle;
    @Schema(description = "Assignment title") private String title;
    @Schema(description = "Brief and instructions") private String description;
    @Schema(description = "Submission deadline; null means open-ended") private LocalDateTime dueDate;
    @Schema(description = "Maximum achievable marks") private BigDecimal maxScore;
    @Schema(description = "OPEN, CLOSED or ARCHIVED") private String status;
    @Schema(description = "Number of submissions received") private long submissionCount;
    @Schema(description = "Creation timestamp") private LocalDateTime createdAt;
    @Schema(description = "Last update timestamp") private LocalDateTime updatedAt;
}
