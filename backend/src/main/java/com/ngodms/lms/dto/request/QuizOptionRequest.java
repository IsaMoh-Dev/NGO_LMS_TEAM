package com.ngodms.lms.dto.request;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.Data;

/** One answer option for a quiz question. */
@Data
public class QuizOptionRequest {

    @NotBlank(message = "Option text is required")
    private String optionText;

    /** Exactly one option per question must carry true. */
    @NotNull(message = "isCorrect flag is required")
    private Boolean isCorrect;
}
