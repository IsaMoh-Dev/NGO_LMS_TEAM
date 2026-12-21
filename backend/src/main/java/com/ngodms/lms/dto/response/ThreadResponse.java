package com.ngodms.lms.dto.response;

import lombok.Data;

import java.time.LocalDateTime;

/**
 * Discussion thread projection.
 * postCount shows how active the thread is without loading all posts.
 * assignmentId is null for general course threads.
 */
@Data
public class ThreadResponse {
    private Long id;
    private Long courseId;
    private String courseTitle;
    /** Null for general course discussions. */
    private Long assignmentId;
    private String assignmentTitle;
    private Long createdById;
    private String createdByName;
    private String title;
    /** Number of posts in this thread. */
    private long postCount;
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;
}
