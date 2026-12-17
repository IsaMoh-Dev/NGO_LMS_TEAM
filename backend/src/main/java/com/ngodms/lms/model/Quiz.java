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

/**
 * An assessable unit attached to a course: marks, passing threshold, optional time
 * limit and retake policy. Questions and options are stored separately and are
 * replaced wholesale when a quiz update supplies a question set.
 */
@Entity
@Table(name = "quizzes")
@Getter
@Setter
@NoArgsConstructor
public class Quiz extends BaseEntity {

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "course_id", nullable = false)
    private Course course;

    @Column(nullable = false, length = 200)
    private String title;

    @Column(columnDefinition = "TEXT")
    private String description;

    @Column(name = "total_marks", nullable = false, precision = 8, scale = 2)
    private BigDecimal totalMarks;

    @Column(name = "passing_marks", nullable = false, precision = 8, scale = 2)
    private BigDecimal passingMarks;

    @Column(name = "duration_minutes")
    private Integer durationMinutes;

    /**
     * Whether a student may start a new attempt after submitting an earlier one.
     * Nullable on purpose so schema evolution via ddl-auto=update cannot break
     * existing rows; null is treated as "retakes not allowed".
     */
    @Column(name = "retakes_allowed")
    private Boolean retakesAllowed;

    @Column(nullable = false, length = 30)
    private String type = "QUIZ";
}
