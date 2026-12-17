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

import java.time.LocalDateTime;

/**
 * A resource attached to a course: either metadata for an external URL or a record
 * for a server-stored upload. Uploaded files are keyed by storedFileName (the UUID
 * name on disk); fileUrl points at the download endpoint for the client.
 */
@Entity
@Table(name = "course_materials")
@Getter
@Setter
@NoArgsConstructor
public class CourseMaterial extends BaseEntity {

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "course_id", nullable = false)
    private Course course;

    @Column(nullable = false, length = 200)
    private String title;

    @Column(columnDefinition = "TEXT")
    private String description;

    @Column(name = "file_url", nullable = false, length = 500)
    private String fileUrl;

    /**
     * UUID filename on disk (e.g. "a3f7...pdf"). Null for URL-only materials.
     * Used by loadMaterialFile() to find the actual file — not the integer id.
     */
    @Column(name = "stored_file_name", length = 255)
    private String storedFileName;

    @Column(name = "material_type", length = 50)
    private String materialType;

    @Column(name = "uploaded_at", updatable = false)
    private LocalDateTime uploadedAt;
}
