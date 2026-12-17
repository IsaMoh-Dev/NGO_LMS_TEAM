package com.ngodms.lms.dto.request;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotNull;
import lombok.Data;

import java.util.Map;

@Data
@Schema(description = "Submits an in-progress attempt; the answer map is persisted for auditing.")
public class QuizSubmitRequest {

    @Schema(description = "Attempt id returned by the start endpoint", requiredMode = Schema.RequiredMode.REQUIRED)
    @NotNull(message = "Attempt ID is required")
    private Long attemptId;

    @Schema(description = "Question id -> selected option id; unanswered questions may be omitted",
            requiredMode = Schema.RequiredMode.REQUIRED)
    @NotNull(message = "Answers are required")
    private Map<Long, Long> answers;
}
