package com.ngodms.lms.dto.request;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.Data;

import java.math.BigDecimal;
import java.util.List;

@Data
@Schema(description = "One quiz question with its options; SINGLE_CHOICE or TRUE_FALSE with exactly one correct option.")
public class QuizQuestionRequest {

    @Schema(description = "Question text shown to learners", requiredMode = Schema.RequiredMode.REQUIRED)
    @NotBlank(message = "Question text is required")
    private String questionText;

    @Schema(description = "SINGLE_CHOICE or TRUE_FALSE; defaults to SINGLE_CHOICE when blank",
            requiredMode = Schema.RequiredMode.REQUIRED)
    @NotBlank(message = "Question type is required")
    private String questionType;

    @Schema(description = "Marks awarded for a correct answer", requiredMode = Schema.RequiredMode.REQUIRED)
    @NotNull(message = "Marks are required")
    @DecimalMin(value = "0.0", inclusive = false, message = "Marks must be positive")
    private BigDecimal marks;

    @Schema(description = "Display order within the quiz")
    private Integer questionOrder;

    @Schema(description = "Two or more options with exactly one flagged correct", requiredMode = Schema.RequiredMode.REQUIRED)
    private List<QuizOptionRequest> options;
}
