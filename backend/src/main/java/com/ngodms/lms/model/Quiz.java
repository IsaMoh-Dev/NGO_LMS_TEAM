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
 * Maps to the "quizzes" table.
 * A quiz belongs to one course and can have many questions (stored in QuizQuestion).
 *
 * When a student attempts the quiz:
 *   - A QuizAttempt row is created (status = IN_PROGRESS)
 *   - Each selected answer is saved in QuizAttemptAnswer
 *   - On submit, the score is calculated and the attempt becomes SUBMITTED
 */
@Entity
@Table(name = "quizzes")
@Getter @Setter
@NoArgsConstructor
public class Quiz extends BaseEntity {

    // The course this quiz is part of
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "course_id", nullable = false)
    private Course course;

    @Column(nullable = false, length = 200)
    private String title;

    @Column(columnDefinition = "TEXT")
    private String description;

    // e.g. 10.00 — the maximum score a student can get
    @Column(name = "total_marks", nullable = false, precision = 8, scale = 2)
    private BigDecimal totalMarks;

    // e.g. 6.00 — the minimum score needed to pass (defaults to 60% of totalMarks)
    @Column(name = "passing_marks", nullable = false, precision = 8, scale = 2)
    private BigDecimal passingMarks;

    // How many minutes the student has to finish — null means unlimited time
    @Column(name = "duration_minutes")
    private Integer durationMinutes;

    // Can the student attempt the quiz again after submitting?
    // null is treated as false (no retakes allowed)
    @Column(name = "retakes_allowed")
    private Boolean retakesAllowed;

    // Free label: "QUIZ", "EXAM", etc.
    @Column(nullable = false, length = 30)
    private String type = "QUIZ";

    // Instructions shown to the student before they start the attempt.
    @Column(columnDefinition = "TEXT")
    private String instructions;

    // Maximum number of attempts allowed; null means same as retakesAllowed logic.
    @Column(name = "max_attempts")
    private Integer maxAttempts;

    // If true, questions are shown in a random order each attempt.
    @Column(name = "shuffle_questions", nullable = false)
    private boolean shuffleQuestions = false;
}
