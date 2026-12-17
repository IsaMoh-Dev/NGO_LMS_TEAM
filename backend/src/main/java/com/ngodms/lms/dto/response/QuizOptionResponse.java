package com.ngodms.lms.dto.response;

import com.fasterxml.jackson.annotation.JsonInclude;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

@Data
@JsonInclude(JsonInclude.Include.NON_NULL)
@Schema(description = "Option projection; the correct-answer marker exists only in staff-facing responses.")
public class QuizOptionResponse {

    @Schema(description = "Option id")
    private Long id;

    @Schema(description = "Owning question id")
    private Long questionId;

    @Schema(description = "Option text")
    private String optionText;

    /**
     * Only populated for staff callers. Omitted entirely for student-facing quiz
     * payloads so correct answers cannot be read before attempting.
     */
    @Schema(description = "Present (true/false) only for staff callers; absent for learners")
    private Boolean isCorrect;
}
