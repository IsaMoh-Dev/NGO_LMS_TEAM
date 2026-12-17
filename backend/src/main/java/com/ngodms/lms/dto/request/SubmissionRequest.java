package com.ngodms.lms.dto.request;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

@Data
@Schema(description = "Student submission payload. Provide at least submissionText or fileUrl.")
public class SubmissionRequest {

    @Schema(description = "Written answer or notes")
    private String submissionText;

    @Schema(description = "URL to an attached file (external link)")
    private String fileUrl;
}
