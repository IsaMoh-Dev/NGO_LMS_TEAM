package com.ngodms.lms.dto.response;

import lombok.Data;

import java.time.LocalDateTime;

/** One notification row projection. */
@Data
public class NotificationResponse {
    private Long id;
    /** Category: ASSIGNMENT_DEADLINE, SUBMISSION_GRADED, etc. */
    private String type;
    private String title;
    private String message;
    /** Optional deep-link to the related resource. */
    private String link;
    private boolean read;
    private LocalDateTime createdAt;
}
