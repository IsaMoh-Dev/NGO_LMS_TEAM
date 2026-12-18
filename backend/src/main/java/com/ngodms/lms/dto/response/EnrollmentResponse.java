package com.ngodms.lms.dto.response;

import lombok.Data;

import java.time.LocalDate;

/** Enrollment projection with course and learner summaries. */
@Data
public class EnrollmentResponse {
    private Long id;
    private Long courseId;
    private String courseTitle;
    private Long userId;
    private String userName;
    private LocalDate enrollmentDate;
    /** ENROLLED, COMPLETED or DROPPED. */
    private String status;
    private LocalDate completionDate;
}
