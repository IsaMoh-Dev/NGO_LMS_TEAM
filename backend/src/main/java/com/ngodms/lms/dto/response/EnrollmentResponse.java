package com.ngodms.lms.dto.response;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

import java.time.LocalDate;

@Data
@Schema(description = "Enrollment projection with course and learner summaries.")
public class EnrollmentResponse {

    @Schema(description = "Enrollment id")
    private Long id;

    @Schema(description = "Enrolled course id")
    private Long courseId;

    @Schema(description = "Enrolled course title")
    private String courseTitle;

    @Schema(description = "Learner account id")
    private Long userId;

    @Schema(description = "Learner display name")
    private String userName;

    @Schema(description = "Date the learner enrolled")
    private LocalDate enrollmentDate;

    @Schema(description = "ENROLLED, COMPLETED or DROPPED")
    private String status;

    @Schema(description = "Set when the status moves to COMPLETED")
    private LocalDate completionDate;
}
