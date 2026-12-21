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

import java.time.LocalDateTime;

/**
 * Maps to the "quiz_attempt_answers" table.
 * Records exactly which option the student chose for each question.
 *
 * Why store this?
 *   - If we only stored the total score, we could never review "what did the student pick?"
 *   - This row makes the attempt fully auditable — instructors can review every answer
 *
 * One row per question per attempt. Null selectedOption means the student skipped it.
 */
@Entity
@Table(name = "quiz_attempt_answers")
@Getter @Setter
@NoArgsConstructor
public class QuizAttemptAnswer extends BaseEntity {

    // Which attempt this answer belongs to
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "attempt_id", nullable = false)
    private QuizAttempt attempt;

    // Which question was answered
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "question_id", nullable = false)
    private QuizQuestion question;

    // Which option the student selected (null if they skipped the question)
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "selected_option_id")
    private QuizOption selectedOption;

    // Was this answer correct? Pre-computed at submit time.
    @Column(nullable = false)
    private Boolean correct;

    // When the student selected this answer
    @Column(name = "selected_at", nullable = false)
    private LocalDateTime selectedAt = LocalDateTime.now();
}
