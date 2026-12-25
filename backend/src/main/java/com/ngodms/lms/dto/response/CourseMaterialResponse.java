package com.ngodms.lms.dto.response;

import lombok.Data;

import java.time.LocalDateTime;

/** Course material projection. fileUrl points at the download endpoint for uploaded files. */
@Data
public class CourseMaterialResponse {
    private Long id;
    private Long courseId;
    private String courseTitle;
    private String title;
    private String description;
    private String fileUrl;
    /** VIDEO, AUDIO, PDF, DOCUMENT, PRESENTATION, LINK, IMAGE or OTHER. */
    private String materialType;
    private int orderIndex;
    /** False means draft — only visible to staff. */
    private boolean isPublished;
    private LocalDateTime uploadedAt;
}
