package com.ngodms.lms.controller;

import com.ngodms.common.response.ApiResponse;
import com.ngodms.common.response.PagedResponse;
import com.ngodms.common.web.Paging;
import com.ngodms.lms.dto.request.CourseMaterialRequest;
import com.ngodms.lms.dto.response.CourseMaterialResponse;
import com.ngodms.lms.dto.response.MaterialFileResponse;
import com.ngodms.lms.service.interfaces.CourseMaterialService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import java.util.List;
import java.util.Map;
import java.util.Set;

/**
 * Course material endpoints. Reads are authenticated; upload/create/update/delete
 * are staff-only. File downloads additionally require enrollment when the caller
 * is a learner — enforced inside the service before any bytes are served.
 */
@Tag(name = "Course materials", description = "Upload, browse and download course resources; downloads are enrollment-gated for learners.")
@RestController
@RequestMapping("/api/lms/materials")
@RequiredArgsConstructor
public class CourseMaterialController {

    private static final Set<String> SORTABLE_PROPERTIES = Set.of("id", "title", "uploadedAt", "createdAt");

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

    @Operation(summary = "List materials, optionally filtered by type, paged",
            description = "Type values: VIDEO, AUDIO, PDF, DOCUMENT, PRESENTATION, LINK, IMAGE, OTHER.")
    @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "200", description = "Paged material list")
    @GetMapping
    public ResponseEntity<ApiResponse<PagedResponse<CourseMaterialResponse>>> getAllMaterials(
            @Parameter(description = "Material type filter") @RequestParam(required = false) String type,
            @Parameter(description = "Zero-based page index") @RequestParam(defaultValue = "0") int page,
            @Parameter(description = "Page size, capped at 200") @RequestParam(defaultValue = "20") int size,
            @Parameter(description = "Sort as '<property>,asc|desc'; allowed: id, title, uploadedAt, createdAt")
            @RequestParam(required = false) String sort) {
        var pageable = Paging.pageable(page, size, sort, SORTABLE_PROPERTIES);
        return ResponseEntity.ok(ApiResponse.success(materialService.getAllMaterials(type, pageable)));
    }

    @Operation(summary = "List one course's materials, optionally by type")
    @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "200", description = "Material list")
    @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "404", description = "No course with that id")
    @GetMapping("/course/{courseId}")
    public ResponseEntity<ApiResponse<List<CourseMaterialResponse>>> getByCourse(
            @PathVariable Long courseId,
            @RequestParam(required = false) String type) {
        List<CourseMaterialResponse> materials = type != null
                ? materialService.getMaterialsByCourseAndType(courseId, type)
                : materialService.getMaterialsByCourse(courseId);
        return ResponseEntity.ok(ApiResponse.success(materials));
    }

    @Operation(summary = "Fetch one material record by id")
    @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "200", description = "Material found")
    @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "404", description = "No material with that id")
    @GetMapping("/{id}")
    public ResponseEntity<ApiResponse<CourseMaterialResponse>> getById(@PathVariable Long id) {
        return ResponseEntity.ok(ApiResponse.success(materialService.getMaterialById(id)));
    }

    /**
     * Serves the stored file behind a material. Access is enforced in the service:
     * staff always, enrolled students for their own courses.
     */
    @Operation(summary = "Download a material's stored file",
            description = "Serves raw bytes outside the ApiResponse envelope. Staff may download any "
                    + "file; learners only files of courses they are enrolled in.")
    @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "200", description = "File bytes")
    @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "403", description = "Learner not enrolled in the material's course")
    @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "404", description = "Material or stored file missing")
    @SecurityRequirement(name = "bearerAuth")
    @GetMapping("/files/{id}")
    public ResponseEntity<org.springframework.core.io.Resource> downloadFile(@PathVariable Long id) {
        MaterialFileResponse file = materialService.loadMaterialFile(id);
        MediaType mediaType = EXTENSION_MEDIA_TYPES.getOrDefault(
                file.getExtension(), MediaType.APPLICATION_OCTET_STREAM);
        return ResponseEntity.ok()
                .contentType(mediaType)
                .header(HttpHeaders.CONTENT_DISPOSITION,
                        "attachment; filename=\"" + file.getFileName() + "\"")
                .body(file.getResource());
    }

    @Operation(summary = "Register a material from an external URL (staff only)")
    @ApiResponses({
            @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "201", description = "Material created"),
            @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "400", description = "Validation failed or unsupported material type")
    })
    @PostMapping
    @PreAuthorize("hasAnyRole('ADMIN','INSTRUCTOR')")
    public ResponseEntity<ApiResponse<CourseMaterialResponse>> create(
            @Valid @RequestBody CourseMaterialRequest request) {
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(ApiResponse.success("Material created", materialService.createMaterial(request)));
    }

    /**
     * Registers a material from a direct file upload; the server stores the file and
     * sets fileUrl to the download endpoint for the created record.
     */
    @Operation(summary = "Upload a material file directly (staff only)",
            description = "Multipart form with courseId, title, optional description/materialType and the "
                    + "file part. Extension whitelist applies; stored under UUID names; fileUrl of the "
                    + "created record points at /files/{id}.")
    @ApiResponses({
            @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "201", description = "File stored and material registered"),
            @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "400", description = "Missing file, unsupported extension or unsupported material type")
    })
    @PostMapping(value = "/upload", consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
    @PreAuthorize("hasAnyRole('ADMIN','INSTRUCTOR')")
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

    @Operation(summary = "Update a material record (staff only)")
    @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "200", description = "Material updated")
    @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "404", description = "No material with that id")
    @PutMapping("/{id}")
    @PreAuthorize("hasAnyRole('ADMIN','INSTRUCTOR')")
    public ResponseEntity<ApiResponse<CourseMaterialResponse>> update(
            @PathVariable Long id,
            @Valid @RequestBody CourseMaterialRequest request) {
        return ResponseEntity.ok(ApiResponse.success("Material updated", materialService.updateMaterial(id, request)));
    }

    @Operation(summary = "Delete a material record (staff only)",
            description = "Deletes the database row; the stored file itself remains on disk.")
    @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "200", description = "Material deleted")
    @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "404", description = "No material with that id")
    @DeleteMapping("/{id}")
    @PreAuthorize("hasAnyRole('ADMIN','INSTRUCTOR')")
    public ResponseEntity<ApiResponse<Void>> delete(@PathVariable Long id) {
        materialService.deleteMaterial(id);
        return ResponseEntity.ok(ApiResponse.success("Material deleted", null));
    }
}
