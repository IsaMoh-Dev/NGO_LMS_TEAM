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
 * Application account. Email is the unique login name, password stores only the
 * BCrypt hash, and role holds ADMIN / INSTRUCTOR / STUDENT (legacy spellings may
 * still exist in older rows and are canonicalized when authorities are minted).
 */
@Entity
@Table(name = "users")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class User extends BaseEntity {

    @Column(name = "full_name", nullable = false, length = 150)
    private String fullName;

    /** Unique login identifier; compared case-insensitively via lower-cased storage. */
    @Column(unique = true, nullable = false, length = 150)
    private String email;

    /** BCrypt hash only — never a plain-text password. */
    @Column(nullable = false)
    private String password;

    @Column(name = "phone_number", length = 20)
    private String phoneNumber;

    @Column(nullable = false, length = 50)
    private String role;

    /** False blocks login immediately and, thanks to the principal guard, existing tokens too. */
    @Column(nullable = false)
    private Boolean active = true;
}
