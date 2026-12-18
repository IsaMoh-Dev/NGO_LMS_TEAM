package com.ngodms.lms.dto.response;

import lombok.Data;

import java.math.BigDecimal;
import java.time.LocalDateTime;

/** Assignment projection. */
@Data
public class AssignmentResponse {
    private Long id;
    private Long courseId;
    private String courseTitle;
    private String title;
    private String description;
    private LocalDateTime dueDate;
    private BigDecimal maxScore;
    /** OPEN, CLOSED or ARCHIVED. */
    private String status;
    private long submissionCount;
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;
}
