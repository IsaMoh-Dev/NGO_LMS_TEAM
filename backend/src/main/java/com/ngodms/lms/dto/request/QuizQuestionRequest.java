package com.ngodms.lms.dto.request;

import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.Data;

import java.math.BigDecimal;
import java.util.List;

/** One quiz question with its options. Must have exactly one correct option. */
@Data
public class QuizQuestionRequest {

    @NotBlank(message = "Question text is required")
    private String questionText;

    /** SINGLE_CHOICE or TRUE_FALSE. Defaults to SINGLE_CHOICE when blank. */
    @NotBlank(message = "Question type is required")
    private String questionType;

    @NotNull(message = "Marks are required")
    @DecimalMin(value = "0.0", inclusive = false, message = "Marks must be positive")
    private BigDecimal marks;

    private Integer questionOrder;

    /** At least two options; exactly one must carry isCorrect=true. */
    private List<QuizOptionRequest> options;
}
