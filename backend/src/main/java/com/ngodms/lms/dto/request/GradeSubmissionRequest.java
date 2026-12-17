package com.ngodms.lms.dto.request;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.NotNull;
import lombok.Data;

import java.math.BigDecimal;

@Data
@Schema(description = "Grading payload applied by staff after reviewing a submission.")
public class GradeSubmissionRequest {

    @Schema(description = "Score awarded, must not exceed the assignment's maxScore",
            requiredMode = Schema.RequiredMode.REQUIRED)
    @NotNull(message = "Score is required")
    @DecimalMin(value = "0.0", message = "Score cannot be negative")
    private BigDecimal score;

    @Schema(description = "Written feedback for the student")
    private String feedback;
}
