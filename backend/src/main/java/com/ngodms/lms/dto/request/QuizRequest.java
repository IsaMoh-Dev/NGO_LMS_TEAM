package com.ngodms.lms.dto.request;

import jakarta.validation.Valid;
import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import lombok.Data;

import java.math.BigDecimal;
import java.util.List;

/** Quiz create/update payload including questions and options. */
@Data
public class QuizRequest {

    @NotNull(message = "Course ID is required")
    private Long courseId;

    @NotBlank(message = "Title is required")
    @Size(max = 200, message = "Title must not exceed 200 characters")
    private String title;

    private String description;

    @NotNull(message = "Total marks are required")
    @DecimalMin(value = "0.0", inclusive = false, message = "Total marks must be positive")
    private BigDecimal totalMarks;

    /** Defaults to 60% of totalMarks when omitted. */
    @DecimalMin(value = "0.0", inclusive = false, message = "Passing marks must be positive")
    private BigDecimal passingMarks;

    /** Time allowed per attempt in minutes; unlimited when omitted. */
    private Integer durationMinutes;

    /** Whether students may attempt again after submitting. Defaults to false. */
    private Boolean retakesAllowed;

    /** Free label such as QUIZ or EXAM. Defaults to QUIZ. */
    private String type;

    /** Instructions shown before the student starts the attempt. */
    private String instructions;

    /** Maximum number of attempts allowed; null uses retakesAllowed logic. */
    private Integer maxAttempts;

    /** If true, questions are shown in a random order each attempt. */
    private Boolean shuffleQuestions;

    /** Supplying this array REPLACES all existing questions and options on update. */
    @Valid
    private List<QuizQuestionRequest> questions;
}
