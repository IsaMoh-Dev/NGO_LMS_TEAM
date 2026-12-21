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
 * Parent class for every database entity.
 *
 * Instead of copying id + createdAt + updatedAt into every table class,
 * all entities just extend this — they inherit the three fields automatically.
 *
 * @MappedSuperclass = "copy my columns into the child table, but I have no table of my own"
 */
@Getter
@Setter
@NoArgsConstructor
@MappedSuperclass
public abstract class BaseEntity {

    // Auto-incremented primary key — the database generates the number.
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    // Set once when the row is first saved; never changed again (updatable = false).
    @Column(name = "created_at", updatable = false)
    private LocalDateTime createdAt;

    // Refreshed by Hibernate every time the row is updated.
    @Column(name = "updated_at")
    private LocalDateTime updatedAt;

    // JPA calls this automatically just before INSERT — sets createdAt.
    @PrePersist
    protected void onCreate() {
        createdAt = LocalDateTime.now();
    }

    // JPA calls this automatically just before UPDATE — refreshes updatedAt.
    @PreUpdate
    protected void onUpdate() {
        updatedAt = LocalDateTime.now();
    }
}
