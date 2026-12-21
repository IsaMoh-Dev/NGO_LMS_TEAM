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

/**
 * Maps to the "quiz_options" table.
 * One answer choice for a quiz question.
 *
 * Rules enforced by the service (not the DB):
 *   - Every question must have at least 2 options
 *   - Exactly ONE option per question must have isCorrect = true
 *
 * Note: students never see isCorrect — it is stripped before the response
 * is sent to them. Only staff can see which option is correct.
 */
@Entity
@Table(name = "quiz_options")
@Getter @Setter
@NoArgsConstructor
public class QuizOption extends BaseEntity {

    // The question this option belongs to
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "question_id", nullable = false)
    private QuizQuestion question;

    // The text shown to the student, e.g. "Non-Governmental Organisation"
    @Column(name = "option_text", nullable = false, columnDefinition = "TEXT")
    private String optionText;

    // true for the correct answer; false for all others
    @Column(name = "is_correct", nullable = false)
    private Boolean isCorrect = false;
}
