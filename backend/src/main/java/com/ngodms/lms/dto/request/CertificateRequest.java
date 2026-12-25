package com.ngodms.lms.dto.request;

import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.NotNull;
import lombok.Data;

import java.math.BigDecimal;

/** Issues a certificate. Requires the learner's enrollment to be COMPLETED. */
@Data
public class CertificateRequest {

    @NotNull(message = "Course ID is required")
    private Long courseId;

    @NotNull(message = "User ID is required")
    private Long userId;

    /** Optional quiz score snapshot recorded on the certificate. */
    @DecimalMin(value = "0.0", message = "Score cannot be negative")
    private BigDecimal score;

    private String description;

    /** Achievement level: DISTINCTION, MERIT or PASS. */
    private String grade;
}
