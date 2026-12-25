package com.ngodms.lms.service.impl;

import com.ngodms.common.exception.BadRequestException;
import com.ngodms.common.exception.ResourceNotFoundException;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.core.io.Resource;
import org.springframework.core.io.UrlResource;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.Locale;
import java.util.Set;
import java.util.UUID;

/**
 * Saves and loads uploaded course material files from the local disk.
 *
 * Security measures:
 *   - Files are stored with UUID names (e.g. "a3f7-...pdf") not the original filename.
 *     This prevents one upload from overwriting another.
 *   - Path traversal protection: load() checks the resolved path starts inside the
 *     configured root directory, so "../etc/passwd" attacks are blocked.
 *   - Only specific file extensions are allowed (pdf, docx, mp4, etc.)
 *
 * Configuration: set app.upload.dir in application.properties (or UPLOAD_DIR env var).
 * Default: ./uploads (relative to where the app runs).
 *
 * Production note: local disk storage does not survive container restarts.
 * Replace with S3 or similar for production deployments.
 */
@Service
public class MaterialStorageService {

    private static final Set<String> ALLOWED_EXTENSIONS = Set.of(
            "pdf", "doc", "docx", "ppt", "pptx", "xls", "xlsx",
            "png", "jpg", "jpeg", "gif", "mp4", "mp3", "zip", "txt", "csv");

    @Value("${app.upload.dir}")
    private String root;

    public String store(MultipartFile file) {
        if (file == null || file.isEmpty()) {
            throw new BadRequestException("An uploaded file is required.");
        }
        String original = file.getOriginalFilename();
        String extension = extensionOf(original);
        if (!ALLOWED_EXTENSIONS.contains(extension)) {
            throw new BadRequestException(
                    "Unsupported file type '" + extension + "'. Allowed types: "
                            + String.join(", ", ALLOWED_EXTENSIONS) + ".");
        }

        String storedName = UUID.randomUUID() + "." + extension;
        Path target = rootDir().resolve(storedName);
        try {
            Files.createDirectories(rootDir());
            file.transferTo(target);
        } catch (IOException e) {
            throw new IllegalStateException("Could not store the uploaded file.", e);
        }
        return storedName;
    }

    public Resource load(String storedName) {
        Path rootDir = rootDir();
        Path target = rootDir.resolve(storedName).normalize();
        if (!target.startsWith(rootDir)) {
            throw new BadRequestException("Invalid material file reference.");
        }
        try {
            UrlResource resource = new UrlResource(target.toUri());
            if (!resource.exists()) {
                throw new ResourceNotFoundException("Material file not found.");
            }
            return resource;
        } catch (IOException e) {
            throw new IllegalStateException("Could not read the material file.", e);
        }
    }

    public String extensionOf(String filename) {
        if (filename == null) {
            throw new BadRequestException("The uploaded file must have a name.");
        }
        int dot = filename.lastIndexOf('.');
        if (dot < 0 || dot == filename.length() - 1) {
            throw new BadRequestException("The uploaded file must have a recognizable extension.");
        }
        return filename.substring(dot + 1).trim().toLowerCase(Locale.ROOT);
    }

    private Path rootDir() {
        return Paths.get(root).toAbsolutePath().normalize();
    }

    /**
     * Deletes a stored file from disk. Called when a material or submission is deleted
     * so files do not accumulate indefinitely. Silently ignores missing files — the
     * DB row is the source of truth; a missing file is not an error.
     */
    public void delete(String storedName) {
        if (storedName == null || storedName.isBlank()) return;
        try {
            Path target = rootDir().resolve(storedName).normalize();
            if (target.startsWith(rootDir())) {
                Files.deleteIfExists(target);
            }
        } catch (IOException e) {
            // Log but do not propagate — a missing or unreadable file should not
            // prevent the DB row from being deleted.
            org.slf4j.LoggerFactory.getLogger(MaterialStorageService.class)
                    .warn("Could not delete stored file '{}': {}", storedName, e.getMessage());
        }
    }
}
