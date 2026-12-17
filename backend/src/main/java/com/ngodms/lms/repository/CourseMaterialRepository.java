package com.ngodms.lms.repository;

import com.ngodms.lms.model.CourseMaterial;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;

import java.util.List;

/** Material data access including the paged type-filtered listing for the catalog endpoint. */
@Repository
public interface CourseMaterialRepository extends JpaRepository<CourseMaterial, Long> {
    List<CourseMaterial> findByCourseId(Long courseId);
    List<CourseMaterial> findByCourseIdAndMaterialType(Long courseId, String materialType);
    Page<CourseMaterial> findByMaterialType(String materialType, Pageable pageable);
    long countByCourseId(Long courseId);

    @Modifying
    void deleteByCourseId(Long courseId);
}
