package com.ngodms.lms.dto.response;

import lombok.Data;

import java.time.LocalDateTime;

/** Course projection including child-resource counts. */
@Data
public class CourseResponse {
    private Long id;
    private String title;
    private String description;
    private Long instructorId;
    private String instructorName;
    private Integer duration;
    /** ACTIVE, DRAFT or ARCHIVED. */
    private String status;
    private Long materialCount;
    private Long quizCount;
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;
}
