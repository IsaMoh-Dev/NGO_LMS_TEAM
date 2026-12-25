package com.ngodms.lms.dto.request;

import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import lombok.Data;

import java.math.BigDecimal;
import java.time.LocalDateTime;

/** Assignment create/update payload. */
@Data
public class AssignmentRequest {

    @NotNull(message = "Course ID is required")
    @NotNull(message = "Course ID is required")
    private Long courseId;

    @NotBlank(message = "Title is required")
    @Size(max = 200, message = "Title must not exceed 200 characters")
    private String title;

    private String description;

    /** Submission deadline; null means open-ended. */
    private LocalDateTime dueDate;

    /** Maximum marks. Defaults to 100 when omitted. */
    @DecimalMin(value = "0.0", inclusive = false, message = "Max score must be positive")
    private BigDecimal maxScore;

    /** OPEN, CLOSED or ARCHIVED. Defaults to OPEN. */
    private String status;
}
