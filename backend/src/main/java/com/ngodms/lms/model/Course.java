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

/**
 * Maps to the "courses" table.
 * The central entity — almost everything in the LMS belongs to a course:
 * materials, quizzes, enrollments, assignments, attendance, certificates.
 *
 * Status lifecycle:
 *   DRAFT → being prepared by instructor
 *   ACTIVE → visible to students and open for enrollment
 *   ARCHIVED → kept for records but no longer active
 */
@Entity
@Table(name = "courses")
@Getter @Setter
@NoArgsConstructor
public class Course extends BaseEntity {

    @Column(nullable = false, length = 200)
    private String title;

    @Column(columnDefinition = "TEXT")  // TEXT = no length limit in the DB
    private String description;

    // FetchType.LAZY = don't load the instructor from DB unless you actually use it
    // JoinColumn = stores instructor_id in the courses table (foreign key)
    // nullable = a course can exist without an instructor assigned
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "instructor_id")
    private User instructor;

    @Column(name = "duration")
    private Integer duration;  // in hours

    @Column(nullable = false, length = 30)
    private String status = "ACTIVE";  // default on create
}
