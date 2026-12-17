package com.ngodms.lms.dto.response;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

import java.math.BigDecimal;
import java.util.List;

@Data
@Schema(description = "Question projection with its options.")
public class QuizQuestionResponse {

    @Schema(description = "Question id")
    private Long id;

    @Schema(description = "Owning quiz id")
    private Long quizId;

    @Schema(description = "Question text")
    private String questionText;

    @Schema(description = "SINGLE_CHOICE or TRUE_FALSE")
    private String questionType;

    @Schema(description = "Marks awarded when answered correctly")
    private BigDecimal marks;

    @Schema(description = "Display order within the quiz")
    private Integer questionOrder;

    @Schema(description = "Answer options")
    private List<QuizOptionResponse> options;
}
