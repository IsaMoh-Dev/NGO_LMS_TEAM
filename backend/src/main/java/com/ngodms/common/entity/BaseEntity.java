package com.ngodms.common.entity;

import jakarta.persistence.Column;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.MappedSuperclass;
import jakarta.persistence.PrePersist;
import jakarta.persistence.PreUpdate;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.time.LocalDateTime;

/**
 * Shared identity and audit columns for every JPA entity: auto-generated id plus
 * createdAt/updatedAt maintained automatically by the lifecycle callbacks below.
 * Domain classes extend this instead of re-declaring their own id and timestamp
 * fields.
 */
@Getter
@Setter
@NoArgsConstructor
@MappedSuperclass
public abstract class BaseEntity {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    /** Set once on first persist; never updated afterwards (updatable = false). */
    @Column(name = "created_at", updatable = false)
    private LocalDateTime createdAt;

    /** Refreshed by Hibernate on every UPDATE of the row. */
    @Column(name = "updated_at")
    private LocalDateTime updatedAt;

    @PrePersist
    protected void onCreate() {
        createdAt = LocalDateTime.now();
    }

    @PreUpdate
    protected void onUpdate() {
        updatedAt = LocalDateTime.now();
    }
}
