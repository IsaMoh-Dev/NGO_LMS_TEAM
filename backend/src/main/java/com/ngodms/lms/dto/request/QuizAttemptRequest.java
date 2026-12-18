package com.ngodms.lms.dto.request;

import jakarta.validation.constraints.NotNull;
import lombok.Data;

/** Starts a quiz attempt. Student callers are always bound to their own account. */
@Data
public class QuizAttemptRequest {

    @NotNull(message = "Quiz ID is required")
    private Long quizId;

    @NotNull(message = "User ID is required")
    private Long userId;
}
