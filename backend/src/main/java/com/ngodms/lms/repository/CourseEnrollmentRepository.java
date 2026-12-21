package com.ngodms.lms.repository;

import com.ngodms.lms.model.CourseEnrollment;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

/**
 * ENROLLMENT repository.
 *
 * Study note: the three-field finder matches the UNIQUE constraint
 * (course_id + user_id) in the database — it powers duplicate-enrollment
 * prevention and drop/reactivate logic in the service.
 *
 * @Modifying deletes are JPQL bulk deletes used when a course or user is
 * removed: cheaper and safer than loading every row into memory first.
 */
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
