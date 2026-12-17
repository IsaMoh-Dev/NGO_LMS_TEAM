package com.ngodms.lms.repository;

import com.ngodms.lms.model.Assignment;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.stereotype.Repository;

import java.util.List;

/** Assignment data access. */
@Repository
public interface AssignmentRepository extends JpaRepository<Assignment, Long> {

    List<Assignment> findByCourseId(Long courseId);

    Page<Assignment> findByCourseId(Long courseId, Pageable pageable);

    long countByCourseId(Long courseId);

    @Modifying
    void deleteByCourseId(Long courseId);
}
