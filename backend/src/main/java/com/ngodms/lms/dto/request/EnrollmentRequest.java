package com.ngodms.lms.dto.request;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotNull;
import lombok.Data;

@Data
@Schema(description = "Enrollment payload. Students are bound to their own account regardless of the userId sent.")
public class EnrollmentRequest {

    @Schema(description = "Course to enroll into", requiredMode = Schema.RequiredMode.REQUIRED)
    @NotNull(message = "Course ID is required")
    private Long courseId;

    @Schema(description = "Learner account id; ignored for student callers, who always enroll themselves")
    @NotNull(message = "User ID is required")
    private Long userId;
}
