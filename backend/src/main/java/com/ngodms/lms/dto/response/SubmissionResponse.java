package com.ngodms.lms.dto.response;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

import java.math.BigDecimal;
import java.time.LocalDateTime;

@Data
@Schema(description = "Assignment submission projection.")
public class SubmissionResponse {
    @Schema(description = "Submission id") private Long id;
    @Schema(description = "Assignment id") private Long assignmentId;
    @Schema(description = "Assignment title") private String assignmentTitle;
    @Schema(description = "Student account id") private Long studentId;
    @Schema(description = "Student display name") private String studentName;
    @Schema(description = "Written answer") private String submissionText;
    @Schema(description = "Attached file URL") private String fileUrl;
    @Schema(description = "When the student submitted") private LocalDateTime submittedAt;
    @Schema(description = "Score awarded by staff; null until graded") private BigDecimal score;
    @Schema(description = "Max score of the assignment") private BigDecimal maxScore;
    @Schema(description = "Written feedback from staff") private String feedback;
    @Schema(description = "When staff graded it") private LocalDateTime gradedAt;
    @Schema(description = "Name of the staff member who graded it") private String gradedByName;
    @Schema(description = "SUBMITTED or GRADED") private String status;
    @Schema(description = "Submission creation timestamp") private LocalDateTime createdAt;
}
