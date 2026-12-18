package com.ngodms.lms.dto.response;

import lombok.Data;

import java.math.BigDecimal;
import java.time.LocalDateTime;

/** Quiz attempt projection with grading outcome. */
@Data
public class QuizAttemptResponse {
    private Long id;
    private Long quizId;
    private String quizTitle;
    private Long userId;
    private String userName;
    private LocalDateTime startedAt;
    private LocalDateTime submittedAt;
    private BigDecimal score;
    private BigDecimal totalMarks;
    /** IN_PROGRESS or SUBMITTED. */
    private String status;
    /** True/false once submitted; null while in progress. */
    private Boolean passed;
}
