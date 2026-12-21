package com.ngodms.lms.service.interfaces;

import com.ngodms.common.response.PagedResponse;
import com.ngodms.lms.dto.request.CourseMaterialRequest;
import com.ngodms.lms.dto.response.CourseMaterialResponse;
import com.ngodms.lms.dto.response.MaterialFileResponse;
import org.springframework.data.domain.Pageable;
import org.springframework.web.multipart.MultipartFile;

import java.util.List;

/**
 * MATERIAL service contract — two creation paths: link a URL, or upload a
 * real file (which MaterialStorageService saves to disk). File downloads
 * are access-checked here as well.
 */
public interface CourseMaterialService {

    PagedResponse<CourseMaterialResponse> getAllMaterials(String type, Pageable pageable);

    List<CourseMaterialResponse> getMaterialsByCourse(Long courseId);

    List<CourseMaterialResponse> getMaterialsByCourseAndType(Long courseId, String type);

    CourseMaterialResponse getMaterialById(Long id);

    CourseMaterialResponse createMaterial(CourseMaterialRequest request);

    CourseMaterialResponse updateMaterial(Long id, CourseMaterialRequest request);

    void deleteMaterial(Long id);

    /**
     * Stores the uploaded file and registers a material record whose fileUrl points
     * at the download endpoint for the new record.
     */
    CourseMaterialResponse uploadMaterial(Long courseId, String title, String description,
                                          String materialType, MultipartFile file);

    /**
     * Resolves the stored file for a material after verifying the caller may access
     * it: staff always, students only when enrolled in the material's course.
     */
    MaterialFileResponse loadMaterialFile(Long materialId);
}
