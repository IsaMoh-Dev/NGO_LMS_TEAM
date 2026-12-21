package com.ngodms.lms.model;

import com.ngodms.common.entity.BaseEntity;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.FetchType;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Table;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.math.BigDecimal;

/**
 * Maps to the "quiz_questions" table.
 * One question inside a quiz. Each question has 2+ answer options stored in QuizOption.
 *
 * Supported types (questionType field):
 *   SINGLE_CHOICE → one correct option from several choices
 *   TRUE_FALSE    → exactly two options: True and False
 *
 * questionOrder controls the display order (1, 2, 3...).
 * marks is how many points a correct answer earns.
 */
@Entity
@Table(name = "quiz_questions")
@Getter @Setter
@NoArgsConstructor
public class QuizQuestion extends BaseEntity {

    // The quiz this question belongs to
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "quiz_id", nullable = false)
    private Quiz quiz;

    // The question text shown to the student, e.g. "What does NGO stand for?"
    @Column(name = "question_text", nullable = false, columnDefinition = "TEXT")
    private String questionText;

    // "SINGLE_CHOICE" or "TRUE_FALSE"
    @Column(name = "question_type", nullable = false, length = 50)
    private String questionType;

    // Points awarded for a correct answer, e.g. 2.00
    @Column(nullable = false, precision = 8, scale = 2)
    private BigDecimal marks;

    // 1-based display order within the quiz
    @Column(name = "question_order")
    private Integer questionOrder;
}
