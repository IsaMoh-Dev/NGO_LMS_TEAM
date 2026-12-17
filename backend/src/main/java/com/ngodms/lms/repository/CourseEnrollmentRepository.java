package com.ngodms.lms.repository;

import com.ngodms.lms.model.CourseEnrollment;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

/** Enrollment data access; exists/find checks back duplicate prevention and drop-reactivation. */
@Repository
public interface CourseEnrollmentRepository extends JpaRepository<CourseEnrollment, Long> {
    List<CourseEnrollment> findByCourseId(Long courseId);
    List<CourseEnrollment> findByUserId(Long userId);
    Optional<CourseEnrollment> findByCourseIdAndUserId(Long courseId, Long userId);
    boolean existsByCourseIdAndUserId(Long courseId, Long userId);
    long countByStatus(String status);

    @Modifying
    void deleteByCourseId(Long courseId);

    @Modifying
    void deleteByUserId(Long userId);
}
