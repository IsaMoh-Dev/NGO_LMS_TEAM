package com.ngodms.lms.dto.response;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

import java.math.BigDecimal;
import java.time.LocalDateTime;

@Data
@Schema(description = "Certificate projection; the serial number is the public verification handle.")
public class CertificateResponse {

    @Schema(description = "Certificate id")
    private Long id;

    @Schema(description = "Unguessable serial used by the public verify endpoint")
    private String serialNumber;

    @Schema(description = "Certified course id")
    private Long courseId;

    @Schema(description = "Certified course title")
    private String courseTitle;

    @Schema(description = "Learner account id")
    private Long userId;

    @Schema(description = "Learner display name")
    private String userName;

    @Schema(description = "Issuance timestamp")
    private LocalDateTime issuedAt;

    @Schema(description = "Quiz score snapshot recorded at issuance")
    private BigDecimal score;

    @Schema(description = "Free-form description")
    private String description;
}
