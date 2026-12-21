package com.ngodms.lms.model;

import com.ngodms.common.entity.BaseEntity;
import com.ngodms.user.model.User;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.FetchType;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Table;
import jakarta.persistence.UniqueConstraint;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.math.BigDecimal;
import java.time.LocalDateTime;

/**
 * Maps to the "assignment_submissions" table.
 * One row = one student's answer to one assignment.
 *
 * Status flow:
 *   SUBMITTED → student submitted their work, waiting for grading
 *   GRADED    → staff gave a score and optional feedback
 *
 * Re-submission overwrites this same row (not a new row).
 * The unique constraint ensures one student = one submission per assignment.
 */
@Entity
@Table(
    name = "assignment_submissions",
    uniqueConstraints = @UniqueConstraint(
        name = "uq_submission_assignment_student",
        columnNames = {"assignment_id", "student_id"}
    )
)
@Getter @Setter
@NoArgsConstructor
public class AssignmentSubmission extends BaseEntity {

    // The assignment this response is for
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "assignment_id", nullable = false)
    private Assignment assignment;

    // The student who submitted
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "student_id", nullable = false)
    private User student;

    // The student's written answer (can be null if they attached a file instead)
    @Column(name = "submission_text", columnDefinition = "TEXT")
    private String submissionText;

    // URL to an attached file (can be null if they wrote text instead)
    @Column(name = "file_url", length = 500)
    private String fileUrl;

    // When the student hit "Submit"
    @Column(name = "submitted_at", nullable = false)
    private LocalDateTime submittedAt;

    // The score given by staff (null until graded)
    @Column(precision = 8, scale = 2)
    private BigDecimal score;

    // Written feedback from staff (null until graded)
    @Column(columnDefinition = "TEXT")
    private String feedback;

    // When a staff member graded it (null until graded)
    @Column(name = "graded_at")
    private LocalDateTime gradedAt;

    // Which staff member graded it (null until graded)
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "graded_by_id")
    private User gradedBy;

    // SUBMITTED → GRADED after staff grades it
    @Column(nullable = false, length = 30)
    private String status = "SUBMITTED";
}
