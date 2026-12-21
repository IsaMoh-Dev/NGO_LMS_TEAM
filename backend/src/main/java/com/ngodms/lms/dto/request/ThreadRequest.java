package com.ngodms.lms.dto.request;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import lombok.Data;

/**
 * Create a discussion thread.
 * courseId is always required.
 * assignmentId is optional — set it only for assignment discussions.
 */
@Data
public class ThreadRequest {

    @NotNull(message = "Course ID is required")
    private Long courseId;

    /** Null for general course discussions; set for assignment-specific threads. */
    private Long assignmentId;

    @NotBlank(message = "Title is required")
    @Size(max = 300, message = "Title must not exceed 300 characters")
    private String title;
}
