package com.ngodms.lms.dto.request;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import lombok.Data;

/** Course create/update payload. Status defaults to ACTIVE when omitted. */
@Data
public class CourseRequest {

    @NotBlank(message = "Title is required")
    @Size(max = 200, message = "Title must not exceed 200 characters")
    private String title;

    private String description;

    /** Instructor account id; omit on update to keep the current instructor. */
    private Long instructorId;

    /** Planned duration in hours. */
    private Integer duration;

    /** ACTIVE, DRAFT or ARCHIVED. */
    private String status;
}
