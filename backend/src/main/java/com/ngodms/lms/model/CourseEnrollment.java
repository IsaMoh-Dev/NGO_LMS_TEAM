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

import java.time.LocalDate;

/**
 * Maps to the "course_enrollments" table.
 * Records that a specific student is (or was) enrolled in a specific course.
 *
 * Status values:
 *   ENROLLED   → currently enrolled and learning
 *   COMPLETED  → finished the course (completionDate is set)
 *   DROPPED    → student left the course (soft delete — row is kept for history)
 *
 * Important: The unique constraint (course + student) means one row per pair.
 * When a student drops and re-enrolls, the SAME ROW is reactivated (not a new one).
 * This prevents duplicate rows for the same person in the same course.
 */
@Entity
@Table(
        name = "course_enrollments",
        uniqueConstraints = @UniqueConstraint(
                name = "uq_course_user",
                columnNames = {"course_id", "user_id"}
        )
)
@Getter @Setter
@NoArgsConstructor
public class CourseEnrollment extends BaseEntity {

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "course_id", nullable = false)
    private Course course;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "user_id", nullable = false)
    private User user;

    // The date when the student enrolled
    @Column(name = "enrollment_date")
    private LocalDate enrollmentDate;

    // ENROLLED by default; moves to COMPLETED or DROPPED
    @Column(nullable = false, length = 30)
    private String status = "ENROLLED";

    // Set when the status changes to COMPLETED; null otherwise
    @Column(name = "completion_date")
    private LocalDate completionDate;
}
