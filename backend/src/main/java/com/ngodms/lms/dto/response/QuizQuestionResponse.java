package com.ngodms.lms.dto.response;

import lombok.Data;

import java.math.BigDecimal;
import java.util.List;

/** Question projection with its options. */
@Data
public class QuizQuestionResponse {
    private Long id;
    private Long quizId;
    private String questionText;
    /** SINGLE_CHOICE or TRUE_FALSE. */
    private String questionType;
    private BigDecimal marks;
    private Integer questionOrder;
    private List<QuizOptionResponse> options;
}
