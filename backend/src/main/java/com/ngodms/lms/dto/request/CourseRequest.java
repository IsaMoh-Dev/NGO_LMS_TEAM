package com.ngodms.lms.dto.request;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import lombok.Data;

@Data
@Schema(description = "Course create/update payload; status defaults to ACTIVE when omitted.")
public class CourseRequest {

    @Schema(description = "Course title; unique per instructor", requiredMode = Schema.RequiredMode.REQUIRED)
    @NotBlank(message = "Title is required")
    @Size(max = 200, message = "Title must not exceed 200 characters")
    private String title;

    @Schema(description = "Free-form course description")
    private String description;

    @Schema(description = "Instructor account id; omit on update to keep the current instructor")
    private Long instructorId;

    @Schema(description = "Planned duration in hours")
    private Integer duration;

    @Schema(description = "Lifecycle status: ACTIVE, DRAFT or ARCHIVED (legacy/other values are rejected)")
    private String status;
}
