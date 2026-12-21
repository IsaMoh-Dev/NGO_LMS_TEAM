package com.ngodms.user.model;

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

import java.time.LocalDateTime;

/**
 * Stores a temporary 6-digit code for the forgot-password flow.
 *
 * Flow:
 *   1. User calls POST /api/auth/forgot-password → a row is saved here
 *   2. User receives the code (email/SMS in production, server log in dev)
 *   3. User calls POST /api/auth/reset-password with the code → password is changed,
 *      row is marked used=true so the code cannot be used again
 *
 * Rows expire after 15 minutes. A nightly cleanup job removes old rows.
 */
@Entity
@Table(name = "password_reset_tokens")
@Getter @Setter
@NoArgsConstructor
public class PasswordResetToken extends BaseEntity {

    // Which user requested the reset
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "user_id", nullable = false)
    private User user;

    // The 6-digit code sent to the user, e.g. "483921"
    @Column(nullable = false, length = 10)
    private String code;

    // When the code becomes invalid (15 minutes after creation)
    @Column(name = "expires_at", nullable = false)
    private LocalDateTime expiresAt;

    // Flipped to true after the code is consumed — prevents replay attacks
    @Column(nullable = false)
    private boolean used = false;
}
