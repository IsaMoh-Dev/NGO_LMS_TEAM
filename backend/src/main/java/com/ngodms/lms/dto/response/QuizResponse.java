package com.ngodms.lms.dto.response;

import lombok.Data;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;

/** Quiz projection. Questions and answer key appear only on detail views. */
@Data
public class QuizResponse {
    private Long id;
    private Long courseId;
    private String courseTitle;
    private String title;
    private String description;
    private String instructions;
    private BigDecimal totalMarks;
    private BigDecimal passingMarks;
    private Integer durationMinutes;
    private Boolean retakesAllowed;
    private Integer maxAttempts;
    private boolean shuffleQuestions;
    /** Free label such as QUIZ or EXAM. */
    private String type;
    private Integer questionCount;
    private LocalDateTime createdAt;
    private List<QuizQuestionResponse> questions;
}
