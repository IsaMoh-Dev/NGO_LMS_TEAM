package com.ngodms.lms.dto.request;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import lombok.Data;

/** Material create/update payload for URL-registered resources. Use /upload for direct file upload. */
@Data
public class CourseMaterialRequest {

    @NotNull(message = "Course ID is required")
    private Long courseId;

    @NotBlank(message = "Title is required")
    @Size(max = 200, message = "Title must not exceed 200 characters")
    private String title;

    private String description;

    @NotBlank(message = "File URL is required")
    @Size(max = 255, message = "File URL must not exceed 255 characters")
    private String fileUrl;

    /** VIDEO, AUDIO, PDF, DOCUMENT, PRESENTATION, LINK, IMAGE or OTHER. Defaults to OTHER. */
    private String materialType;

    /** Display order inside the course (0 = first). Defaults to 0. */
    private Integer orderIndex;

    /** If false, only staff can see this material (draft). Defaults to true. */
    private Boolean isPublished;
}
