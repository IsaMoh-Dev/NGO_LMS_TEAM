package com.ngodms.lms.dto.request;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import lombok.Data;

import java.time.LocalDate;

/** Course create/update payload. Status defaults to ACTIVE when omitted. */
@Data
public class CourseRequest {

    @NotBlank(message = "Title is required")
    @Size(max = 200, message = "Title must not exceed 200 characters")
    private String title;

    /** One-line summary shown on course cards. */
    @Size(max = 500, message = "Short description must not exceed 500 characters")
    private String shortDescription;

    private String description;

    /** Instructor account id; omit on update to keep the current instructor. */
    private Long instructorId;

    /** Planned duration in hours. */
    private Integer duration;

    /** ACTIVE, DRAFT or ARCHIVED. */
    private String status;

    /** URL to the course banner/thumbnail image. */
    private String thumbnailUrl;

    /** e.g. "Finance", "Leadership", "Health". */
    private String category;

    /** BEGINNER, INTERMEDIATE or ADVANCED. */
    private String level;

    /** Language the course is taught in. Defaults to English. */
    private String language;

    /** When the course officially opens. */
    private LocalDate startDate;

    /** When the course officially closes. */
    private LocalDate endDate;

    /** Maximum number of students; null means unlimited. */
    private Integer maxEnrollments;

    /** Whether a certificate is offered on completion. Defaults to true. */
    private Boolean certificateEnabled;
}
