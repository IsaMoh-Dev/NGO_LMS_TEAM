package com.ngodms.lms.dto.request;

import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.NotNull;
import lombok.Data;

import java.math.BigDecimal;

/** Grading payload applied by staff after reviewing a submission. */
@Data
public class GradeSubmissionRequest {

    /** Must not exceed the assignment's maxScore. */
    @NotNull(message = "Score is required")
    @DecimalMin(value = "0.0", message = "Score cannot be negative")
    private BigDecimal score;

    private String feedback;
}
