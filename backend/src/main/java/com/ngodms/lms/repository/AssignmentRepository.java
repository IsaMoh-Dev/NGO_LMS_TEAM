package com.ngodms.lms.repository;

import com.ngodms.lms.model.Assignment;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.stereotype.Repository;

import java.util.List;

/**
 * ASSIGNMENT repository.
 *
 * Study note: a course delete removes its assignments, but BEFORE that the
 * service deletes their submissions (deleteByCourseId below in the
 * submission repo) — otherwise orphan submissions break foreign keys.
 */
@Repository
public interface AssignmentRepository extends JpaRepository<Assignment, Long> {

    List<Assignment> findByCourseId(Long courseId);

    Page<Assignment> findByCourseId(Long courseId, Pageable pageable);

    @Modifying
    void deleteByCourseId(Long courseId);
}
