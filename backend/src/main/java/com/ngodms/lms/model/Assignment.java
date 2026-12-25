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
import java.time.LocalDateTime;

/**
 * Maps to the "assignments" table.
 * Represents a task (essay, project, etc.) that the instructor sets for students.
 *
 * Student responses are stored in AssignmentSubmission (a separate table).
 * This entity only holds the assignment definition and marking criteria.
 *
 * Status values:
 *   OPEN     → students can still submit
 *   CLOSED   → no more submissions accepted
 *   ARCHIVED → kept for history but no longer visible
 */
@Entity
@Table(name = "assignments")
@Getter @Setter
@NoArgsConstructor
public class Assignment extends BaseEntity {

    // The course this assignment belongs to
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "course_id", nullable = false)
    private Course course;

    @Column(nullable = false, length = 200)
    private String title;

    @Column(columnDefinition = "TEXT")
    private String description;  // the task brief / instructions

    // After this date, new submissions are rejected
    @Column(name = "due_date")
    private LocalDateTime dueDate;  // null = no deadline

    // Detailed task brief — more specific than description.
    @Column(columnDefinition = "TEXT")
    private String instructions;

    // What kind of submission is accepted:
    //   TEXT — written answer only
    //   FILE — uploaded file only
    //   BOTH — either text or file (default)
    @Column(name = "submission_type", nullable = false, length = 20)
    private String submissionType = "BOTH";

    // Maximum achievable score, default 100
    @Column(name = "max_score", nullable = false, precision = 8, scale = 2)
    private BigDecimal maxScore = new BigDecimal("100");

    // OPEN by default when created
    @Column(nullable = false, length = 30)
    private String status = "OPEN";
}
