package com.ngodms.lms.dto.response;

import lombok.Data;

import java.math.BigDecimal;
import java.time.LocalDateTime;

/** Assignment submission projection with grading outcome. */
@Data
public class SubmissionResponse {
    private Long id;
    private Long assignmentId;
    private String assignmentTitle;
    private Long studentId;
    private String studentName;
    private String submissionText;
    private String fileUrl;
    private LocalDateTime submittedAt;
    private BigDecimal score;
    private BigDecimal maxScore;
    private String feedback;
    private LocalDateTime gradedAt;
    private String gradedByName;
    /** SUBMITTED or GRADED. */
    private String status;
    private LocalDateTime createdAt;
}
