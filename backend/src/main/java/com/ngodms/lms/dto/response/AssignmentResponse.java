package com.ngodms.lms.dto.response;

import lombok.Data;

import java.math.BigDecimal;
import java.time.LocalDateTime;

/** Assignment projection with all fields. */
@Data
public class AssignmentResponse {
    private Long id;
    private Long courseId;
    private String courseTitle;
    private String title;
    private String description;
    /** Detailed task brief. */
    private String instructions;
    private LocalDateTime dueDate;
    private BigDecimal maxScore;
    /** OPEN, CLOSED or ARCHIVED. */
    private String status;
    /** TEXT, FILE or BOTH. */
    private String submissionType;
    private long submissionCount;
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;
}
