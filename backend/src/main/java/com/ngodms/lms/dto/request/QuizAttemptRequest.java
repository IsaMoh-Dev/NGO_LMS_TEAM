package com.ngodms.lms.dto.request;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotNull;
import lombok.Data;

@Data
@Schema(description = "Starts a quiz attempt; student callers are bound to their own account.")
public class QuizAttemptRequest {

    @Schema(description = "Quiz to attempt", requiredMode = Schema.RequiredMode.REQUIRED)
    @NotNull(message = "Quiz ID is required")
    private Long quizId;

    @Schema(description = "Learner account id; ignored for student callers, who always attempt as themselves")
    @NotNull(message = "User ID is required")
    private Long userId;
}
