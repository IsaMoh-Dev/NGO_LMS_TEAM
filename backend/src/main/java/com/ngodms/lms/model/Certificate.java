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
 * A completion certificate issued to a student for a course. The serial number is
 * an unguessable UUID used for public verification.
 */
@Entity
@Table(
        name = "certificates",
        uniqueConstraints = {
                @UniqueConstraint(name = "uq_certificate_serial", columnNames = "serial_number"),
                @UniqueConstraint(name = "uq_certificate_course_user", columnNames = {"course_id", "user_id"})
        }
)
@Getter
@Setter
@NoArgsConstructor
public class Certificate extends BaseEntity {

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "course_id", nullable = false)
    private Course course;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "user_id", nullable = false)
    private User user;

    @Column(name = "serial_number", nullable = false, length = 40)
    private String serialNumber;

    @Column(name = "issued_at", nullable = false)
    private LocalDateTime issuedAt;

    /** Optional quiz score snapshot recorded at issuance time. */
    @Column(precision = 8, scale = 2)
    private BigDecimal score;

    @Column(columnDefinition = "TEXT")
    private String description;
}
