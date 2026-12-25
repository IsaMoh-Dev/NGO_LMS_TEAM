package com.ngodms.lms.dto.response;

import lombok.Data;

import java.math.BigDecimal;
import java.time.LocalDateTime;

/** Certificate projection. The serial number is the public verification handle. */
@Data
public class CertificateResponse {
    private Long id;
    /** Unguessable UUID serial for the public verify endpoint. */
    private String serialNumber;
    private Long courseId;
    private String courseTitle;
    private Long userId;
    private String userName;
    private LocalDateTime issuedAt;
    private BigDecimal score;
    /** DISTINCTION, MERIT or PASS. */
    private String grade;
    private String description;
}
