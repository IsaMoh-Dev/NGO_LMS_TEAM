package com.ngodms.lms.controller.docs;

import com.ngodms.common.response.ApiResponse;
import com.ngodms.common.response.PagedResponse;
import com.ngodms.lms.dto.request.CourseMaterialRequest;
import com.ngodms.lms.dto.response.CourseMaterialResponse;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.core.io.Resource;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.multipart.MultipartFile;

import java.util.List;

/** All Swagger docs for CourseMaterialController. The controller stays clean — it implements this interface. */
@Tag(name = "Course materials",
        description = "Upload, browse and download course resources; downloads are enrollment-gated for learners.")
public interface CourseMaterialControllerDocs {

    @Operation(summary = "List materials, optionally filtered by type, paged",
            description = "Type: VIDEO, AUDIO, PDF, DOCUMENT, PRESENTATION, LINK, IMAGE, OTHER.")
    @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "200", description = "Paged material list")
    ResponseEntity<ApiResponse<PagedResponse<CourseMaterialResponse>>> getAllMaterials(
            @Parameter(description = "Material type filter") @RequestParam(required = false) String type,
            @Parameter(description = "Zero-based page index") @RequestParam(defaultValue = "0") int page,
            @Parameter(description = "Page size, capped at 200") @RequestParam(defaultValue = "20") int size,
            @Parameter(description = "Sort as 'property,asc|desc'; allowed: id, title, uploadedAt, createdAt")
            @RequestParam(required = false) String sort);

    @Operation(summary = "List one course's materials, optionally by type")
    @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "200", description = "Material list")
    @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "404", description = "No course with that id")
    ResponseEntity<ApiResponse<List<CourseMaterialResponse>>> getByCourse(
            @PathVariable Long courseId, @RequestParam(required = false) String type);

    @Operation(summary = "Fetch one material by id")
    @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "200", description = "Material found")
    @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "404", description = "No material with that id")
    ResponseEntity<ApiResponse<CourseMaterialResponse>> getById(@PathVariable Long id);

    @Operation(summary = "Download a material's stored file",
            description = "Staff may download any file; learners only files from courses they are enrolled in.")
    @SecurityRequirement(name = "bearerAuth")
    @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "200", description = "File bytes")
    @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "403", description = "Learner not enrolled")
    @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "404", description = "Material or file missing")
    ResponseEntity<Resource> downloadFile(@PathVariable Long id);

    @Operation(summary = "Register a material from an external URL (staff only)")
    @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "201", description = "Material created")
    @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "400", description = "Validation failed or unsupported type")
    ResponseEntity<ApiResponse<CourseMaterialResponse>> create(@RequestBody CourseMaterialRequest request);

    @Operation(summary = "Upload a material file directly (staff only)",
            description = "Multipart: courseId, title, optional description/materialType and file part. "
                    + "Extension whitelist applies; stored under UUID names.")
    @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "201", description = "File stored and material registered")
    @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "400", description = "Missing file, unsupported extension or type")
    ResponseEntity<ApiResponse<CourseMaterialResponse>> upload(
            @RequestParam Long courseId, @RequestParam String title,
            @RequestParam(required = false) String description,
            @RequestParam(required = false) String materialType,
            @RequestParam("file") MultipartFile file);

    @Operation(summary = "Update a material record (staff only)")
    @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "200", description = "Material updated")
    @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "404", description = "No material with that id")
    ResponseEntity<ApiResponse<CourseMaterialResponse>> update(
            @PathVariable Long id, @RequestBody CourseMaterialRequest request);

    @Operation(summary = "Delete a material record (staff only)",
            description = "Deletes the database row; the stored file on disk is not removed.")
    @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "200", description = "Material deleted")
    @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "404", description = "No material with that id")
    ResponseEntity<ApiResponse<Void>> delete(@PathVariable Long id);
}
