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
 * Maps to the "notifications" table.
 * One row = one alert delivered to one user.
 *
 * type values (use the constants in NotificationTypes):
 *   ASSIGNMENT_DEADLINE  — assignment is due in less than 24 h
 *   SUBMISSION_GRADED    — a submission was graded
 *   ASSIGNMENT_SUBMITTED — staff: a student just submitted
 *   CERTIFICATE_ISSUED   — student received a certificate
 *   MATERIAL_UPLOADED    — new material was added to an enrolled course
 *   ENROLLED             — student was enrolled in a course
 *
 * link is optional — a URL the frontend can navigate to for context.
 */
@Entity
@Table(name = "notifications")
@Getter @Setter
@NoArgsConstructor
public class Notification extends BaseEntity {

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "user_id", nullable = false)
    private User user;

    // Category — drives the icon and colour on the frontend.
    @Column(nullable = false, length = 50)
    private String type;

    @Column(nullable = false, length = 300)
    private String title;

    @Column(nullable = false, columnDefinition = "TEXT")
    private String message;

    // Optional deep-link, e.g. "/assignments/42" or "/courses/7".
    @Column(length = 500)
    private String link;

    // False until the user opens the notification.
    @Column(nullable = false)
    private boolean read = false;
}
