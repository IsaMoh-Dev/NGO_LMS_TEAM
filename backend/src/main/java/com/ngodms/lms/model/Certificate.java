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
 * Maps to the "certificates" table.
 * Issued by staff after a student completes a course.
 *
 * Key design:
 *   - serialNumber is a UUID (e.g. "a3f7-...") — random, unguessable
 *   - Employers can verify by calling GET /api/lms/certificates/verify/{serialNumber}
 *     (this endpoint is public — no login needed)
 *   - One student can only have ONE certificate per course (unique constraint)
 */
@Entity
@Table(
        name = "certificates",
        uniqueConstraints = {
                // Each serial number must be globally unique
                @UniqueConstraint(name = "uq_certificate_serial", columnNames = "serial_number"),
                // One student gets one certificate per course
                @UniqueConstraint(name = "uq_certificate_course_user", columnNames = {"course_id", "user_id"})
        }
)
@Getter @Setter
@NoArgsConstructor
public class Certificate extends BaseEntity {

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "course_id", nullable = false)
    private Course course;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "user_id", nullable = false)
    private User user;

    // Random UUID used for public employer verification — not a sequential number
    @Column(name = "serial_number", nullable = false, length = 40)
    private String serialNumber;

    // When the certificate was issued
    @Column(name = "issued_at", nullable = false)
    private LocalDateTime issuedAt;

    // Optional snapshot of the student's quiz score at the time of issuance
    @Column(precision = 8, scale = 2)
    private BigDecimal score;

    @Column(columnDefinition = "TEXT")
    private String description;

    // Achievement level: DISTINCTION, MERIT, PASS — optional.
    @Column(length = 30)
    private String grade;
}
