package com.ngodms.lms.repository;

import com.ngodms.lms.model.CourseMaterial;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;

import java.util.List;

/**
 * MATERIAL repository.
 *
 * Study note: two finder shapes appear across this project — List<...> for
 * small per-course collections (fine to load fully) and Page<...> for the
 * big catalog listing (must be paginated to stay fast).
 */
@Repository
public interface CourseMaterialRepository extends JpaRepository<CourseMaterial, Long> {
    List<CourseMaterial> findByCourseId(Long courseId);
    List<CourseMaterial> findByCourseIdAndMaterialType(Long courseId, String materialType);
    Page<CourseMaterial> findByMaterialType(String materialType, Pageable pageable);
    long countByCourseId(Long courseId);

    @Modifying
    void deleteByCourseId(Long courseId);
}
