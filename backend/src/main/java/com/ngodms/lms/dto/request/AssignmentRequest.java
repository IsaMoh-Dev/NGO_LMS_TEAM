package com.ngodms.lms.dto.request;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import lombok.Data;

import java.math.BigDecimal;
import java.time.LocalDateTime;

@Data
@Schema(description = "Assignment create/update payload.")
public class AssignmentRequest {

    @Schema(description = "Course this assignment belongs to", requiredMode = Schema.RequiredMode.REQUIRED)
    @NotNull(message = "Course ID is required")
    private Long courseId;

    @Schema(description = "Assignment title", requiredMode = Schema.RequiredMode.REQUIRED)
    @NotBlank(message = "Title is required")
    @Size(max = 200, message = "Title must not exceed 200 characters")
    private String title;

    @Schema(description = "Brief and instructions for the assignment")
    private String description;

    @Schema(description = "Submission deadline; null means open-ended")
    private LocalDateTime dueDate;

    @Schema(description = "Maximum marks; defaults to 100", example = "100")
    @DecimalMin(value = "0.0", inclusive = false, message = "Max score must be positive")
    private BigDecimal maxScore;

    @Schema(description = "OPEN, CLOSED or ARCHIVED; defaults to OPEN")
    private String status;
}
