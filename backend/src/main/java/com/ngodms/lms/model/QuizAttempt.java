package com.ngodms.lms.model;

import com.ngodms.common.entity.BaseEntity;
import com.ngodms.user.model.User;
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
import java.time.LocalDateTime;

/**
 * Maps to the "quiz_attempts" table.
 * Records one student sitting down to take one quiz.
 *
 * Status flow:
 *   IN_PROGRESS → student has started, not yet submitted
 *   SUBMITTED   → student submitted; score is calculated and stored
 *
 * Each selected answer is stored in a separate QuizAttemptAnswer row
 * so we have a full audit trail of what the student chose.
 */
@Entity
@Table(name = "quiz_attempts")
@Getter @Setter
@NoArgsConstructor
public class QuizAttempt extends BaseEntity {

    // Which quiz is being attempted
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "quiz_id", nullable = false)
    private Quiz quiz;

    // Which student is attempting
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "user_id", nullable = false)
    private User user;

    // When the student clicked "Start"
    @Column(name = "started_at")
    private LocalDateTime startedAt;

    // When the student clicked "Submit" (null while IN_PROGRESS)
    @Column(name = "submitted_at")
    private LocalDateTime submittedAt;

    // The calculated score (null until submitted)
    @Column(precision = 8, scale = 2)
    private BigDecimal score;

    // "IN_PROGRESS" until submitted
    @Column(nullable = false, length = 30)
    private String status = "IN_PROGRESS";
}
