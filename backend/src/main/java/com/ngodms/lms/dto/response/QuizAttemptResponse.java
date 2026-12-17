package com.ngodms.lms.dto.response;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

import java.math.BigDecimal;
import java.time.LocalDateTime;

@Data
@Schema(description = "Quiz attempt projection with grading outcome.")
public class QuizAttemptResponse {

    @Schema(description = "Attempt id")
    private Long id;

    @Schema(description = "Attempted quiz id")
    private Long quizId;

    @Schema(description = "Attempted quiz title")
    private String quizTitle;

    @Schema(description = "Learner account id")
    private Long userId;

    @Schema(description = "Learner display name")
    private String userName;

    @Schema(description = "When the attempt began")
    private LocalDateTime startedAt;

    @Schema(description = "When the attempt was submitted; null while in progress")
    private LocalDateTime submittedAt;

    @Schema(description = "Achieved score; null until submitted")
    private BigDecimal score;

    @Schema(description = "Quiz total marks at attempt time")
    private BigDecimal totalMarks;

    @Schema(description = "IN_PROGRESS or SUBMITTED")
    private String status;

    @Schema(description = "Whether the score met the passing threshold; null until submitted")
    private Boolean passed;
}
