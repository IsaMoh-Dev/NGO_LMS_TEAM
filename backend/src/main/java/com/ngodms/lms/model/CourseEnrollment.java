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
 * One learner's seat in one course. The (course, learner) pair is unique, so a drop
 * is stored as status DROPPED and re-enrollment reactivates the same row rather
 * than inserting a second one.
 */
@Entity
@Table(
        name = "course_enrollments",
        uniqueConstraints = @UniqueConstraint(
                name = "uq_course_user",
                columnNames = {"course_id", "user_id"}
        )
)
@Getter
@Setter
@NoArgsConstructor
public class CourseEnrollment extends BaseEntity {

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "course_id", nullable = false)
    private Course course;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "user_id", nullable = false)
    private User user;

    @Column(name = "enrollment_date")
    private LocalDate enrollmentDate;

    @Column(nullable = false, length = 30)
    private String status = "ENROLLED";

    @Column(name = "completion_date")
    private LocalDate completionDate;
}
