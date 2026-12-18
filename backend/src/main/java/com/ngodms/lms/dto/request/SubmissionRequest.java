package com.ngodms.lms.dto.request;

import lombok.Data;

/** Student submission payload. At least submissionText or fileUrl must be provided. */
@Data
public class SubmissionRequest {

    private String submissionText;

    private String fileUrl;
}
