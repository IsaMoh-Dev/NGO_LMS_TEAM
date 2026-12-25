package com.ngodms.lms.service.impl;

import com.ngodms.common.exception.BadRequestException;
import com.ngodms.common.exception.ResourceNotFoundException;
import com.ngodms.common.response.PagedResponse;
import com.ngodms.lms.dto.request.CourseMaterialRequest;
import com.ngodms.lms.dto.response.CourseMaterialResponse;
import com.ngodms.lms.dto.response.MaterialFileResponse;
import com.ngodms.lms.model.Course;
import com.ngodms.lms.model.CourseMaterial;
import com.ngodms.lms.repository.CourseEnrollmentRepository;
import com.ngodms.lms.repository.CourseMaterialRepository;
import com.ngodms.lms.service.impl.MaterialStorageService;
import com.ngodms.lms.service.interfaces.CourseMaterialService;
import com.ngodms.lms.service.interfaces.CourseService;
import com.ngodms.lms.service.interfaces.NotificationService;
import com.ngodms.security.SecurityUtils;
import com.ngodms.user.service.CurrentUserService;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.multipart.MultipartFile;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Locale;
import java.util.Set;

/**
 * Handles material records and file upload/download.
 *
 * Two types of material:
 *   1. URL-only: staff provides an external link (YouTube, Drive, etc.)
 *      → stored in fileUrl, storedFileName is null
 *
 *   2. File upload: staff uploads a file through the /upload endpoint
 *      → file is saved to disk under a UUID name (e.g. "a3f7-...pdf")
 *      → storedFileName = the UUID filename (used to find the file later)
 *      → fileUrl = "/api/lms/materials/files/{id}" (the download endpoint)
 *
 * Download security:
 *   - Staff can always download
 *   - Students can only download if they are enrolled in the material's course
 */
@Service
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class CourseMaterialServiceImpl implements CourseMaterialService {

    private static final Set<String> ALLOWED_MATERIAL_TYPES =
            Set.of("VIDEO", "AUDIO", "PDF", "DOCUMENT", "PRESENTATION", "LINK", "IMAGE", "OTHER");

    private final CourseMaterialRepository materialRepository;
    private final CourseService courseService;
    private final CourseEnrollmentRepository enrollmentRepository;
    private final CurrentUserService currentUserService;
    private final MaterialStorageService storageService;
    private final NotificationService notificationService;

    @Override
    public PagedResponse<CourseMaterialResponse> getAllMaterials(String type, Pageable pageable) {
        Page<CourseMaterial> page = type != null
                ? materialRepository.findByMaterialType(requireSupportedType(type), pageable)
                : materialRepository.findAll(pageable);
        PagedResponse<CourseMaterialResponse> resp = new PagedResponse<>();
        resp.setContent(page.getContent().stream().map(this::toResponse).toList());
        resp.setPage(page.getNumber());
        resp.setSize(page.getSize());
        resp.setTotalElements(page.getTotalElements());
        resp.setTotalPages(page.getTotalPages());
        resp.setHasNext(page.hasNext());
        return resp;
    }

    @Override
    public List<CourseMaterialResponse> getMaterialsByCourse(Long courseId) {
        courseService.findCourseOrThrow(courseId);
        return materialRepository.findByCourseId(courseId).stream()
                .map(this::toResponse)
                .toList();
    }

    @Override
    public List<CourseMaterialResponse> getMaterialsByCourseAndType(Long courseId, String type) {
        courseService.findCourseOrThrow(courseId);
        return materialRepository.findByCourseIdAndMaterialType(courseId, requireSupportedType(type)).stream()
                .map(this::toResponse)
                .toList();
    }

    @Override
    public CourseMaterialResponse getMaterialById(Long id) {
        return toResponse(findOrThrow(id));
    }

    @Override
    @Transactional
    public CourseMaterialResponse createMaterial(CourseMaterialRequest request) {
        Course course = courseService.findCourseOrThrow(request.getCourseId());

        CourseMaterial material = new CourseMaterial();
        applyRequest(material, course, request);
        CourseMaterialResponse saved = toResponse(materialRepository.save(material));

        // Notify all ENROLLED students — same as uploadMaterial.
        enrollmentRepository.findByCourseId(request.getCourseId()).stream()
                .filter(e -> "ENROLLED".equals(e.getStatus()))
                .forEach(e -> notificationService.create(
                        e.getUser().getId(),
                        "MATERIAL_UPLOADED",
                        "New material in: " + course.getTitle(),
                        "\"" + material.getTitle() + "\" has been added to " + course.getTitle() + ".",
                        "/courses/" + request.getCourseId() + "/materials"
                ));
        return saved;
    }

    @Override
    @Transactional
    public CourseMaterialResponse updateMaterial(Long id, CourseMaterialRequest request) {
        CourseMaterial material = findOrThrow(id);
        Course course = courseService.findCourseOrThrow(request.getCourseId());

        applyRequest(material, course, request);

        return toResponse(materialRepository.save(material));
    }

    @Override
    @Transactional
    public void deleteMaterial(Long id) {
        CourseMaterial material = materialRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("CourseMaterial", id));
        // Remove the physical file first; silently ignored if it was URL-only or already gone.
        storageService.delete(material.getStoredFileName());
        materialRepository.deleteById(id);
    }

    @Override
    @Transactional
    public CourseMaterialResponse uploadMaterial(Long courseId, String title, String description,
                                                String materialType, MultipartFile file) {
        if (title == null || title.isBlank()) {
            throw new BadRequestException("Title is required.");
        }
        Course course = courseService.findCourseOrThrow(courseId);

        String storedName = storageService.store(file);

        CourseMaterial material = new CourseMaterial();
        material.setCourse(course);
        material.setTitle(title.trim());
        material.setDescription(description);
        material.setMaterialType(materialType == null || materialType.isBlank()
                ? "OTHER"
                : requireSupportedType(materialType));
        material.setUploadedAt(LocalDateTime.now());
        // Persist the UUID filename so loadMaterialFile can find the actual file on disk.
        material.setStoredFileName(storedName);

        // Persist first to get the row id, then set the client-facing download URL.
        material = materialRepository.save(material);
        material.setFileUrl("/api/lms/materials/files/" + material.getId());
        CourseMaterialResponse saved = toResponse(materialRepository.save(material));

        // Notify all ENROLLED students in the course about new material.
        enrollmentRepository.findByCourseId(courseId).stream()
                .filter(e -> "ENROLLED".equals(e.getStatus()))
                .forEach(e -> notificationService.create(
                        e.getUser().getId(),
                        "MATERIAL_UPLOADED",
                        "New material in: " + course.getTitle(),
                        "\"" + title.trim() + "\" has been added to " + course.getTitle() + ".",
                        "/courses/" + courseId + "/materials"
                ));
        return saved;
    }

    @Override
    @Transactional(readOnly = true)
    public MaterialFileResponse loadMaterialFile(Long materialId) {
        CourseMaterial material = findOrThrow(materialId);

        if (SecurityUtils.isStudent()) {
            Long currentUserId = currentUserService.requireCurrentUser().getId();
            if (!enrollmentRepository.existsByCourseIdAndUserId(
                    material.getCourse().getId(), currentUserId)) {
                throw new org.springframework.security.access.AccessDeniedException(
                        "You must be enrolled in the material's course to download it.");
            }
        }

        // Use storedFileName (the UUID on disk) rather than the integer id from fileUrl.
        // Legacy URL-only materials have a null storedFileName; downloading them is not
        // supported (they have no stored bytes), so we report the resource as missing.
        String storedName = material.getStoredFileName();
        if (storedName == null || storedName.isBlank()) {
            throw new com.ngodms.common.exception.ResourceNotFoundException(
                    "No stored file for this material. Use the fileUrl to access the external resource.");
        }
        MaterialFileResponse payload = new MaterialFileResponse();
        payload.setResource(storageService.load(storedName));
        payload.setExtension(storageService.extensionOf(storedName));
        payload.setFileName(material.getTitle().replaceAll("[^A-Za-z0-9._-]", "_")
                + "." + payload.getExtension());
        return payload;
    }

    private void applyRequest(CourseMaterial material, Course course, CourseMaterialRequest request) {
        material.setCourse(course);
        material.setTitle(request.getTitle());
        material.setDescription(request.getDescription());
        material.setFileUrl(request.getFileUrl());
        material.setMaterialType(request.getMaterialType() == null || request.getMaterialType().isBlank()
                ? "OTHER"
                : requireSupportedType(request.getMaterialType()));
        if (request.getOrderIndex() != null) material.setOrderIndex(request.getOrderIndex());
        if (request.getIsPublished() != null) material.setIsPublished(request.getIsPublished());
    }

    private String requireSupportedType(String raw) {
        String normalized = raw.trim().toUpperCase(Locale.ROOT);
        if (!ALLOWED_MATERIAL_TYPES.contains(normalized)) {
            throw new BadRequestException(
                    "Unsupported material type: " + raw + ". Allowed values: "
                            + String.join(", ", ALLOWED_MATERIAL_TYPES) + ".");
        }
        return normalized;
    }

    private CourseMaterial findOrThrow(Long id) {
        return materialRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("CourseMaterial", id));
    }

    private CourseMaterialResponse toResponse(CourseMaterial m) {
        CourseMaterialResponse resp = new CourseMaterialResponse();
        resp.setId(m.getId());
        resp.setCourseId(m.getCourse().getId());
        resp.setCourseTitle(m.getCourse().getTitle());
        resp.setTitle(m.getTitle());
        resp.setDescription(m.getDescription());
        resp.setFileUrl(m.getFileUrl());
        resp.setMaterialType(m.getMaterialType());
        resp.setOrderIndex(m.getOrderIndex());
        resp.setIsPublished(m.isIsPublished());
        resp.setUploadedAt(m.getUploadedAt());
        return resp;
    }
}
