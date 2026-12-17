package com.ngodms.lms.dto.request;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.Data;

import java.time.LocalDate;

@Data
@Schema(description = "Marks or updates one learner's attendance for one session date.")
public class AttendanceRequest {

    @Schema(description = "Course the session belongs to", requiredMode = Schema.RequiredMode.REQUIRED)
    @NotNull(message = "Course ID is required")
    private Long courseId;

    @Schema(description = "Learner account id; must be enrolled in the course", requiredMode = Schema.RequiredMode.REQUIRED)
    @NotNull(message = "User ID is required")
    private Long userId;

    @Schema(description = "Session date in ISO format (yyyy-MM-dd)", requiredMode = Schema.RequiredMode.REQUIRED)
    @NotNull(message = "Session date is required")
    private LocalDate sessionDate;

    @Schema(description = "PRESENT, ABSENT, LATE or EXCUSED", requiredMode = Schema.RequiredMode.REQUIRED)
    @NotBlank(message = "Attendance status is required")
    private String status;
}
