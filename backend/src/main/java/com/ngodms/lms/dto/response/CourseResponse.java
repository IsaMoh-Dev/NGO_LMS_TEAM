package com.ngodms.lms.dto.response;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

import java.time.LocalDateTime;

@Data
@Schema(description = "Course projection including child-resource counts.")
public class CourseResponse {

    @Schema(description = "Course id")
    private Long id;

    @Schema(description = "Course title")
    private String title;

    @Schema(description = "Course description")
    private String description;

    @Schema(description = "Instructor account id, null when unassigned")
    private Long instructorId;

    @Schema(description = "Instructor display name")
    private String instructorName;

    @Schema(description = "Planned duration in hours")
    private Integer duration;

    @Schema(description = "ACTIVE, DRAFT or ARCHIVED")
    private String status;

    @Schema(description = "Number of uploaded materials for this course")
    private Long materialCount;

    @Schema(description = "Number of quizzes attached to this course")
    private Long quizCount;

    @Schema(description = "Creation timestamp")
    private LocalDateTime createdAt;

    @Schema(description = "Last update timestamp")
    private LocalDateTime updatedAt;
}
