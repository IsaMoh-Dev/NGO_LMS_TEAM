package com.ngodms.lms.dto.response;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;

@Data
@Schema(description = "Quiz projection; questions and the answer key appear only on detail views, "
        + "and the answer key is stripped for learner callers.")
public class QuizResponse {

    @Schema(description = "Quiz id")
    private Long id;

    @Schema(description = "Owning course id")
    private Long courseId;

    @Schema(description = "Owning course title")
    private String courseTitle;

    @Schema(description = "Quiz title")
    private String title;

    @Schema(description = "Quiz description")
    private String description;

    @Schema(description = "Sum of achievable marks")
    private BigDecimal totalMarks;

    @Schema(description = "Passing threshold")
    private BigDecimal passingMarks;

    @Schema(description = "Time allowed per attempt, in minutes")
    private Integer durationMinutes;

    @Schema(description = "Whether retaking after submission is allowed")
    private Boolean retakesAllowed;

    @Schema(description = "Free label such as QUIZ or EXAM")
    private String type;

    @Schema(description = "Number of questions in the quiz")
    private Integer questionCount;

    @Schema(description = "Creation timestamp")
    private LocalDateTime createdAt;

    @Schema(description = "Questions with options; present only on detail views")
    private List<QuizQuestionResponse> questions;
}
