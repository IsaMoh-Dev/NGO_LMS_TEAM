package com.ngodms.lms.dto.response;

import com.fasterxml.jackson.annotation.JsonInclude;
import lombok.Data;

/** Option projection. isCorrect is omitted for learner-facing quiz views. */
@Data
@JsonInclude(JsonInclude.Include.NON_NULL)
public class QuizOptionResponse {
    private Long id;
    private Long questionId;
    private String optionText;
    /** Present only for staff callers. Absent entirely for learners. */
    private Boolean isCorrect;
}
