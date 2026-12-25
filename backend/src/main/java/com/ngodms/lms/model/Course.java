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

import java.time.LocalDate;

/**
 * Maps to the "courses" table.
 * The central entity — almost everything in the LMS belongs to a course.
 *
 * Status lifecycle:
 *   DRAFT    → being prepared by instructor, not visible to students
 *   ACTIVE   → visible to students and open for enrollment
 *   ARCHIVED → kept for records but no longer active
 *
 * Level values: BEGINNER, INTERMEDIATE, ADVANCED
 */
@Entity
@Table(name = "courses")
@Getter @Setter
@NoArgsConstructor
public class Course extends BaseEntity {

    @Column(nullable = false, length = 200)
    private String title;

    // One-line summary shown on course cards / search results.
    @Column(name = "short_description", length = 500)
    private String shortDescription;

    @Column(columnDefinition = "TEXT")
    private String description;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "instructor_id")
    private User instructor;

    @Column(name = "duration")
    private Integer duration;  // in hours

    @Column(nullable = false, length = 30)
    private String status = "ACTIVE";

    // URL to the course banner/thumbnail shown on listing pages.
    @Column(name = "thumbnail_url", length = 500)
    private String thumbnailUrl;

    // e.g. "Finance", "Leadership", "Health" — used for filtering.
    @Column(length = 100)
    private String category;

    // BEGINNER, INTERMEDIATE, ADVANCED
    @Column(length = 30)
    private String level;

    // Language the course is taught in, e.g. "English", "Arabic".
    @Column(length = 50)
    private String language = "English";

    // When the course officially opens.
    @Column(name = "start_date")
    private LocalDate startDate;

    // When the course officially closes.
    @Column(name = "end_date")
    private LocalDate endDate;

    // Maximum students allowed; null means unlimited.
    @Column(name = "max_enrollments")
    private Integer maxEnrollments;

    // If true, a certificate is automatically offered on COMPLETED enrollment.
    @Column(name = "certificate_enabled", nullable = false)
    private boolean certificateEnabled = true;
}
