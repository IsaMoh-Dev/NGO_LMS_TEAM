package com.ngodms.lms.dto.request;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import lombok.Data;

@Data
@Schema(description = "Material create/update payload for URL-registered resources; use /upload for direct file upload.")
public class CourseMaterialRequest {

    @Schema(description = "Course the material belongs to", requiredMode = Schema.RequiredMode.REQUIRED)
    @NotNull(message = "Course ID is required")
    private Long courseId;

    @Schema(description = "Material title", requiredMode = Schema.RequiredMode.REQUIRED)
    @NotBlank(message = "Title is required")
    @Size(max = 200, message = "Title must not exceed 200 characters")
    private String title;

    @Schema(description = "Free-form description of the resource")
    private String description;

    @Schema(description = "Source URL of the resource", requiredMode = Schema.RequiredMode.REQUIRED)
    @NotBlank(message = "File URL is required")
    @Size(max = 255, message = "File URL must not exceed 255 characters")
    private String fileUrl;

    @Schema(description = "VIDEO, AUDIO, PDF, DOCUMENT, PRESENTATION, LINK, IMAGE or OTHER; defaults to OTHER")
    private String materialType;
}
