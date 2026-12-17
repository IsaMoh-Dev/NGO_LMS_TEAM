package com.ngodms.lms.dto.request;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.Valid;
import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import lombok.Data;

import java.math.BigDecimal;
import java.util.List;

@Data
@Schema(description = "Quiz create/update payload including its questions and options; "
        + "question marks may not sum above total marks.")
public class QuizRequest {

    @Schema(description = "Course the quiz belongs to", requiredMode = Schema.RequiredMode.REQUIRED)
    @NotNull(message = "Course ID is required")
    private Long courseId;

    @Schema(description = "Quiz title", requiredMode = Schema.RequiredMode.REQUIRED)
    @NotBlank(message = "Title is required")
    @Size(max = 200, message = "Title must not exceed 200 characters")
    private String title;

    @Schema(description = "Free-form quiz description")
    private String description;

    @Schema(description = "Sum of achievable marks", example = "10", requiredMode = Schema.RequiredMode.REQUIRED)
    @NotNull(message = "Total marks are required")
    @DecimalMin(value = "0.0", inclusive = false, message = "Total marks must be positive")
    private BigDecimal totalMarks;

    @Schema(description = "Passing threshold; defaults to 60% of total marks when omitted", example = "6")
    @DecimalMin(value = "0.0", inclusive = false, message = "Passing marks must be positive")
    private BigDecimal passingMarks;

    @Schema(description = "Time allowed to finish an attempt, in minutes; unlimited when omitted", example = "30")
    private Integer durationMinutes;

    @Schema(description = "Whether learners may attempt the quiz again after submitting; default false")
    private Boolean retakesAllowed;

    @Schema(description = "Free label such as QUIZ or EXAM; defaults to QUIZ")
    private String type;

    @Schema(description = "Full question set; supplying it REPLACES all existing questions and options")
    @Valid
    private List<QuizQuestionRequest> questions;
}
