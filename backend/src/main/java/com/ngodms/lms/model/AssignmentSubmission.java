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
 * One student's response to an assignment. The (assignment, student) pair is
 * unique so each student submits once; re-submission overwrites the same row.
 * Statuses: SUBMITTED, GRADED.
 */
@Entity
@Table(
    name = "assignment_submissions",
    uniqueConstraints = @UniqueConstraint(
        name = "uq_submission_assignment_student",
        columnNames = {"assignment_id", "student_id"}
    )
)
@Getter
@Setter
@NoArgsConstructor
public class AssignmentSubmission extends BaseEntity {

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "assignment_id", nullable = false)
    private Assignment assignment;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "student_id", nullable = false)
    private User student;

    @Column(name = "submission_text", columnDefinition = "TEXT")
    private String submissionText;

    @Column(name = "file_url", length = 500)
    private String fileUrl;

    @Column(name = "submitted_at", nullable = false)
    private LocalDateTime submittedAt;

    @Column(precision = 8, scale = 2)
    private BigDecimal score;

    @Column(columnDefinition = "TEXT")
    private String feedback;

    @Column(name = "graded_at")
    private LocalDateTime gradedAt;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "graded_by_id")
    private User gradedBy;

    /** SUBMITTED or GRADED. */
    @Column(nullable = false, length = 30)
    private String status = "SUBMITTED";
}
