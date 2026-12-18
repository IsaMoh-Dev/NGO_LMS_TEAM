package com.ngodms.lms.dto.request;

import jakarta.validation.constraints.NotNull;
import lombok.Data;

/** Enrollment payload. Student callers always enroll themselves — the userId field is overridden. */
@Data
public class EnrollmentRequest {

    @NotNull(message = "Course ID is required")
    private Long courseId;

    @NotNull(message = "User ID is required")
    private Long userId;
}
