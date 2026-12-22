package com.ngodms.lms.controller.docs;

import com.ngodms.common.response.ApiResponse;
import com.ngodms.common.response.PagedResponse;
import com.ngodms.lms.dto.request.CourseMaterialRequest;
import com.ngodms.lms.dto.response.CourseMaterialResponse;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import org.springframework.core.io.Resource;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.multipart.MultipartFile;

import java.util.List;

/** Swagger docs for CourseMaterialController. interface holds ONLY the
 *  @Operation/@ApiResponse annotations; the controller implements it and
 *  springdoc reads them from the inherited methods, keeping business code
 *  clean. Tag + security scheme live in SwaggerConfig. */
@Tag(name = "Course materials")
public interface CourseMaterialControllerDocs {

    @Operation(summary = "List materials — paged, optional type filter")
    @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "200", description = "Paged material list")
    ResponseEntity<ApiResponse<PagedResponse<CourseMaterialResponse>>> getAllMaterials(
            @Parameter(description = "VIDEO, AUDIO, PDF, DOCUMENT, PRESENTATION, LINK, IMAGE or OTHER")
            @RequestParam(required = false) String type,
            @Parameter(description = "Zero-based page index") @RequestParam(defaultValue = "0") int page,
            @Parameter(description = "Page size, capped at 200") @RequestParam(defaultValue = "20") int size,
            @Parameter(description = "Sort as 'property,asc|desc'") @RequestParam(required = false) String sort);

    @Operation(summary = "List one course's materials, optional type filter")
    @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "200", description = "Material list")
    ResponseEntity<ApiResponse<List<CourseMaterialResponse>>> getByCourse(
            @PathVariable Long courseId, @RequestParam(required = false) String type);

    @Operation(summary = "Fetch one material by id")
    @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "200", description = "Material found")
    ResponseEntity<ApiResponse<CourseMaterialResponse>> getById(@PathVariable Long id);

    @Operation(summary = "Download a stored file — learners must be enrolled in the material's course")
    @SecurityRequirement(name = "bearerAuth")
    @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "200", description = "File bytes")
    @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "403", description = "Learner not enrolled")
    @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "404", description = "Material or file missing")
    ResponseEntity<Resource> downloadFile(@PathVariable Long id);

    @Operation(summary = "Register a material from an external URL (staff only)")
    @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "201", description = "Material created")
    ResponseEntity<ApiResponse<CourseMaterialResponse>> create(@RequestBody CourseMaterialRequest request);

    @Operation(summary = "Upload a material file directly (staff only) — extension whitelist applies")
    @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "201", description = "File stored and material registered")
    @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "400", description = "Missing file or unsupported extension/type")
    ResponseEntity<ApiResponse<CourseMaterialResponse>> upload(
            @RequestParam Long courseId, @RequestParam String title,
            @RequestParam(required = false) String description,
            @RequestParam(required = false) String materialType,
            @RequestParam("file") MultipartFile file);

    @Operation(summary = "Update a material record (staff only)")
    @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "200", description = "Material updated")
    ResponseEntity<ApiResponse<CourseMaterialResponse>> update(@PathVariable Long id, @RequestBody CourseMaterialRequest request);

    @Operation(summary = "Delete a material record (staff only) — stored file on disk is also deleted")
    @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "200", description = "Material deleted")
    ResponseEntity<ApiResponse<Void>> delete(@PathVariable Long id);
}
