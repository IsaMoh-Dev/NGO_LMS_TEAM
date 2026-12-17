package com.ngodms.lms.dto.request;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.NotNull;
import lombok.Data;

import java.math.BigDecimal;

@Data
@Schema(description = "Issues a certificate; requires the learner's enrollment to be COMPLETED.")
public class CertificateRequest {

    @Schema(description = "Course the certificate covers", requiredMode = Schema.RequiredMode.REQUIRED)
    @NotNull(message = "Course ID is required")
    private Long courseId;

    @Schema(description = "Learner account id", requiredMode = Schema.RequiredMode.REQUIRED)
    @NotNull(message = "User ID is required")
    private Long userId;

    @Schema(description = "Optional quiz score snapshot recorded on the certificate")
    @DecimalMin(value = "0.0", message = "Score cannot be negative")
    private BigDecimal score;

    @Schema(description = "Optional free-form description, e.g. achieved competencies")
    private String description;
}
