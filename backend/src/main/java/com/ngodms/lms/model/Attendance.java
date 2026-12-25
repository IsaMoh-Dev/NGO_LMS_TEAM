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
 * Maps to the "course_attendance" table.
 * Records whether a specific student was present on a specific day for a specific course.
 *
 * Status values: PRESENT, ABSENT, LATE, EXCUSED
 *
 * The unique constraint (course + student + date) means:
 *   - You cannot add two attendance records for the same person on the same day
 *   - If you mark attendance twice, the second call updates the existing row (upsert)
 */
@Entity
@Table(
        name = "course_attendance",
        uniqueConstraints = @UniqueConstraint(
                name = "uq_attendance_course_user_date",
                columnNames = {"course_id", "user_id", "session_date"}
        )
)
@Getter @Setter
@NoArgsConstructor
public class Attendance extends BaseEntity {

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "course_id", nullable = false)
    private Course course;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "user_id", nullable = false)
    private User user;

    // The date of the class session, e.g. 2026-12-18
    @Column(name = "session_date", nullable = false)
    private LocalDate sessionDate;

    // PRESENT / ABSENT / LATE / EXCUSED
    @Column(nullable = false, length = 20)
    private String status;

    // Optional instructor note, e.g. "joined online", "left early".
    @Column(columnDefinition = "TEXT")
    private String notes;
}
