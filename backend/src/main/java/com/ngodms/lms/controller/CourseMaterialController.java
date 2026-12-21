package com.ngodms.lms.controller;

import com.ngodms.common.response.ApiResponse;
import com.ngodms.common.response.PagedResponse;
import com.ngodms.common.web.Paging;
import com.ngodms.lms.controller.docs.CourseMaterialControllerDocs;
import com.ngodms.lms.dto.request.CourseMaterialRequest;
import com.ngodms.lms.dto.response.CourseMaterialResponse;
import com.ngodms.lms.dto.response.MaterialFileResponse;
import com.ngodms.lms.service.interfaces.CourseMaterialService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.core.io.Resource;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.multipart.MultipartFile;

import java.util.List;
import java.util.Map;
import java.util.Set;

/**
 * MATERIALS controller — learning content attached to a course.
 *
 * Study note: materials come in two flavours, handled by one controller:
 *   1) URL materials — just a link (YouTube, Drive) sent as JSON (create/update)
 *   2) Uploaded files — sent as multipart/form-data to /upload and stored on disk
 * The download endpoint streams the file back with a Content-Disposition header,
 * which tells the browser "save this as a file" instead of opening it inline.
 * Swagger docs live in CourseMaterialControllerDocs.
 */
@RestController
@RequestMapping("/api/lms/materials")
@RequiredArgsConstructor
public class CourseMaterialController implements CourseMaterialControllerDocs {

    // Allowed sort columns (same whitelist idea as CourseController).
    private static final Set<String> SORTABLE_PROPERTIES =
            Set.of("id", "title", "uploadedAt", "createdAt");

    // Maps file extension -> HTTP Content-Type for downloads. Browsers need
    // the right type to know how to treat the bytes (show image, save PDF...).
    // Unknown extensions fall back to a generic byte stream.
    private static final Map<String, MediaType> EXTENSION_MEDIA_TYPES = Map.ofEntries(
            Map.entry("pdf", MediaType.APPLICATION_PDF),
            Map.entry("doc", MediaType.APPLICATION_OCTET_STREAM),
            Map.entry("docx", MediaType.APPLICATION_OCTET_STREAM),
            Map.entry("ppt", MediaType.APPLICATION_OCTET_STREAM),
            Map.entry("pptx", MediaType.APPLICATION_OCTET_STREAM),
            Map.entry("xls", MediaType.APPLICATION_OCTET_STREAM),
            Map.entry("xlsx", MediaType.APPLICATION_OCTET_STREAM),
            Map.entry("png", MediaType.IMAGE_PNG),
            Map.entry("jpg", MediaType.IMAGE_JPEG),
            Map.entry("jpeg", MediaType.IMAGE_JPEG),
            Map.entry("gif", MediaType.IMAGE_GIF),
            Map.entry("mp4", MediaType.APPLICATION_OCTET_STREAM),
            Map.entry("mp3", MediaType.APPLICATION_OCTET_STREAM),
            Map.entry("zip", MediaType.APPLICATION_OCTET_STREAM),
            Map.entry("txt", MediaType.TEXT_PLAIN),
            Map.entry("csv", MediaType.TEXT_PLAIN));

    private final CourseMaterialService materialService;

    @GetMapping
    public ResponseEntity<ApiResponse<PagedResponse<CourseMaterialResponse>>> getAllMaterials(
            @RequestParam(required = false) String type,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "20") int size,
            @RequestParam(required = false) String sort) {
        var pageable = Paging.pageable(page, size, sort, SORTABLE_PROPERTIES);
        return ResponseEntity.ok(ApiResponse.success(materialService.getAllMaterials(type, pageable)));
    }

    @GetMapping("/course/{courseId}")
    public ResponseEntity<ApiResponse<List<CourseMaterialResponse>>> getByCourse(
            @PathVariable Long courseId,
            @RequestParam(required = false) String type) {
        List<CourseMaterialResponse> materials = type != null
                ? materialService.getMaterialsByCourseAndType(courseId, type)
                : materialService.getMaterialsByCourse(courseId);
        return ResponseEntity.ok(ApiResponse.success(materials));
    }

    @GetMapping("/{id}")
    public ResponseEntity<ApiResponse<CourseMaterialResponse>> getById(@PathVariable Long id) {
        return ResponseEntity.ok(ApiResponse.success(materialService.getMaterialById(id)));
    }

    // File download returns the raw file, NOT the ApiResponse envelope —
    // the body must be pure bytes so browsers can save them directly.
    // Access rules live in the service: staff always, students only if enrolled.
    @GetMapping("/files/{id}")
    public ResponseEntity<Resource> downloadFile(@PathVariable Long id) {
        MaterialFileResponse file = materialService.loadMaterialFile(id);
        MediaType mediaType = EXTENSION_MEDIA_TYPES.getOrDefault(
                file.getExtension(), MediaType.APPLICATION_OCTET_STREAM);
        return ResponseEntity.ok()
                .contentType(mediaType)
                .header(HttpHeaders.CONTENT_DISPOSITION,
                        "attachment; filename=\"" + file.getFileName() + "\"")
                .body(file.getResource());
    }

    // ── Staff-only writes ────────────────────────────────────

    // Create a URL-based material (link only, no file on our server).
    @PreAuthorize("hasAnyRole('ADMIN','INSTRUCTOR')")
    @PostMapping
    public ResponseEntity<ApiResponse<CourseMaterialResponse>> create(
            @Valid @RequestBody CourseMaterialRequest request) {
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(ApiResponse.success("Material created", materialService.createMaterial(request)));
    }

    // Multipart upload: form fields + the file itself. consumes= tells Spring
    // this endpoint only accepts multipart/form-data requests.
    @PreAuthorize("hasAnyRole('ADMIN','INSTRUCTOR')")
    @PostMapping(value = "/upload", consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
    public ResponseEntity<ApiResponse<CourseMaterialResponse>> upload(
            @RequestParam Long courseId,
            @RequestParam String title,
            @RequestParam(required = false) String description,
            @RequestParam(required = false) String materialType,
            @RequestParam("file") MultipartFile file) {
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(ApiResponse.success("Material uploaded",
                        materialService.uploadMaterial(courseId, title, description, materialType, file)));
    }

    @PreAuthorize("hasAnyRole('ADMIN','INSTRUCTOR')")
    @PutMapping("/{id}")
    public ResponseEntity<ApiResponse<CourseMaterialResponse>> update(
            @PathVariable Long id,
            @Valid @RequestBody CourseMaterialRequest request) {
        return ResponseEntity.ok(ApiResponse.success("Material updated",
                materialService.updateMaterial(id, request)));
    }

    @PreAuthorize("hasAnyRole('ADMIN','INSTRUCTOR')")
    @DeleteMapping("/{id}")
    public ResponseEntity<ApiResponse<Void>> delete(@PathVariable Long id) {
        materialService.deleteMaterial(id);
        return ResponseEntity.ok(ApiResponse.success("Material deleted", null));
    }
}
