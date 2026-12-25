package com.ngodms.user.model;

import com.ngodms.common.entity.BaseEntity;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Table;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

/**
 * Maps to the "users" database table.
 * One row = one account in the system.
 *
 * Roles: ADMIN (full access), INSTRUCTOR (create courses/quizzes), STUDENT (learn)
 * Email is the login name and must be unique across all accounts.
 */
@Entity          // Hibernate will manage this class as a database table
@Table(name = "users")
@Getter @Setter
@NoArgsConstructor @AllArgsConstructor
public class User extends BaseEntity {  // inherits id, createdAt, updatedAt

    @Column(name = "full_name", nullable = false, length = 150)
    private String fullName;

    // The login email — unique index enforced by the DB.
    // Always stored lowercase so "User@NGO.org" == "user@ngo.org".
    @Column(unique = true, nullable = false, length = 150)
    private String email;

    // NEVER stored as plain text — always a BCrypt hash like "$2a$10$..."
    @Column(nullable = false)
    private String password;

    @Column(name = "phone_number", length = 20)
    private String phoneNumber;

    // ADMIN / INSTRUCTOR / STUDENT
    @Column(nullable = false, length = 50)
    private String role;

    // Setting this to false immediately blocks login.
    @Column(nullable = false)
    private Boolean active = true;

    // Short bio shown on the user's profile page.
    @Column(columnDefinition = "TEXT")
    private String bio;

    // URL to the user's profile picture/avatar.
    @Column(name = "profile_image_url", length = 500)
    private String profileImageUrl;

    // Which NGO, department, or unit this person belongs to.
    @Column(length = 200)
    private String organization;
}
