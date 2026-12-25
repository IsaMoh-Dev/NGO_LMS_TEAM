package com.ngodms.lms.dto.response;

import lombok.Data;

import java.time.LocalDate;
import java.time.LocalDateTime;

/** Course projection including child-resource counts and all new fields. */
@Data
public class CourseResponse {
    private Long id;
    private String title;
    private String shortDescription;
    private String description;
    private Long instructorId;
    private String instructorName;
    private Integer duration;
    /** ACTIVE, DRAFT or ARCHIVED. */
    private String status;
    private String thumbnailUrl;
    private String category;
    /** BEGINNER, INTERMEDIATE or ADVANCED. */
    private String level;
    private String language;
    private LocalDate startDate;
    private LocalDate endDate;
    private Integer maxEnrollments;
    private boolean certificateEnabled;
    private Long materialCount;
    private Long quizCount;
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;
}
