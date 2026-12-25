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
 * Maps to the "course_materials" table.
 * Represents a resource (PDF, video, link, etc.) attached to a course.
 *
 * Two types of material:
 *   1. URL-only: fileUrl points to an external link (YouTube, Google Drive, etc.)
 *      In this case storedFileName is null.
 *
 *   2. Uploaded file: the file is stored on the server under a UUID filename.
 *      storedFileName holds that UUID (e.g. "a3f7-...pdf").
 *      fileUrl points to the download endpoint: /api/lms/materials/files/{id}
 *
 * Students can only download files if they are enrolled in the material's course.
 */
@Entity
@Table(name = "course_materials")
@Getter @Setter
@NoArgsConstructor
public class CourseMaterial extends BaseEntity {

    // The course this material belongs to
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "course_id", nullable = false)
    private Course course;

    @Column(nullable = false, length = 200)
    private String title;

    @Column(columnDefinition = "TEXT")
    private String description;

    // For uploads: "/api/lms/materials/files/42"
    // For external links: "https://youtube.com/..."
    @Column(name = "file_url", nullable = false, length = 500)
    private String fileUrl;

    // The UUID filename on disk (e.g. "a3f7-be91-...pdf") — null for URL-only materials.
    // This is what MaterialStorageService uses to find the physical file.
    @Column(name = "stored_file_name", length = 255)
    private String storedFileName;

    // VIDEO, AUDIO, PDF, DOCUMENT, PRESENTATION, LINK, IMAGE, OTHER
    @Column(name = "material_type", length = 50)
    private String materialType;

    // Controls the display order inside the course (0 = first).
    @Column(name = "order_index", nullable = false)
    private int orderIndex = 0;

    // Draft materials (false) are only visible to staff.
    @Column(name = "is_published", nullable = false)
    private boolean isPublished = true;

    @Column(name = "uploaded_at", updatable = false)
    private LocalDateTime uploadedAt;
}
