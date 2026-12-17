package com.ngodms.lms.dto.response;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

import java.time.LocalDateTime;

@Data
@Schema(description = "Course material projection; fileUrl points at the download endpoint for uploaded files.")
public class CourseMaterialResponse {

    @Schema(description = "Material id")
    private Long id;

    @Schema(description = "Owning course id")
    private Long courseId;

    @Schema(description = "Owning course title")
    private String courseTitle;

    @Schema(description = "Material title")
    private String title;

    @Schema(description = "Material description")
    private String description;

    @Schema(description = "API path serving the stored file (for uploads) or the external URL")
    private String fileUrl;

    @Schema(description = "Material type: VIDEO, AUDIO, PDF, DOCUMENT, PRESENTATION, LINK, IMAGE or OTHER")
    private String materialType;

    @Schema(description = "Upload timestamp")
    private LocalDateTime uploadedAt;
}
