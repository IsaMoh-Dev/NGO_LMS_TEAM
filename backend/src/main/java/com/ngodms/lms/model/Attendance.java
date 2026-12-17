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
 * One attendance record per student, per course, per session date.
 */
@Entity
@Table(
        name = "course_attendance",
        uniqueConstraints = @UniqueConstraint(
                name = "uq_attendance_course_user_date",
                columnNames = {"course_id", "user_id", "session_date"}
        )
)
@Getter
@Setter
@NoArgsConstructor
public class Attendance extends BaseEntity {

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "course_id", nullable = false)
    private Course course;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "user_id", nullable = false)
    private User user;

    @Column(name = "session_date", nullable = false)
    private LocalDate sessionDate;

    @Column(nullable = false, length = 20)
    private String status;
}
