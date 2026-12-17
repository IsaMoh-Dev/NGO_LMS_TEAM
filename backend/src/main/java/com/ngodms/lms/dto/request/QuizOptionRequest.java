package com.ngodms.lms.dto.request;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.Data;

@Data
@Schema(description = "One answer option; exactly one option per question carries isCorrect=true.")
public class QuizOptionRequest {

    @Schema(description = "Option text shown to learners", requiredMode = Schema.RequiredMode.REQUIRED)
    @NotBlank(message = "Option text is required")
    private String optionText;

    @Schema(description = "Whether this option is the correct answer", requiredMode = Schema.RequiredMode.REQUIRED)
    @NotNull(message = "isCorrect flag is required")
    private Boolean isCorrect;
}
