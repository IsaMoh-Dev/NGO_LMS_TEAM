package com.ngodms.lms.dto.request;

import jakarta.validation.constraints.NotNull;
import lombok.Data;

import java.util.Map;

/** Submits an in-progress quiz attempt. Answers are persisted for auditing. */
@Data
public class QuizSubmitRequest {

    @NotNull(message = "Attempt ID is required")
    private Long attemptId;

    /** questionId → selectedOptionId. Unanswered questions may be omitted. */
    @NotNull(message = "Answers are required")
    private Map<Long, Long> answers;
}
