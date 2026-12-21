package com.ngodms.lms.dto.response;

import lombok.Data;

import java.time.LocalDateTime;

/** Discussion post (message) projection. */
@Data
public class PostResponse {
    private Long id;
    private Long threadId;
    private Long authorId;
    /** Full name of the message author. */
    private String authorName;
    private String body;
    private LocalDateTime createdAt;
}
