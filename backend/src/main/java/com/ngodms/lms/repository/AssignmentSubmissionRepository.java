package com.ngodms.lms.repository;

import com.ngodms.lms.model.AssignmentSubmission;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

/**
 * SUBMISSION repository (one row = one student's answer to one assignment).
 *
 * findByAssignmentIdAndStudentId backs the "resubmit updates
 * instead of duplicating" rule — if a row exists for that pair, the
 * service overwrites its content and reverts the status to SUBMITTED.
 *
 * The hand-written deletes walk relationships (submission -> assignment ->
 * course) because derived-name deletes cannot join across two hops.
 */
@Repository
public interface AssignmentSubmissionRepository extends JpaRepository<AssignmentSubmission, Long> {

    List<AssignmentSubmission> findByAssignmentId(Long assignmentId);

    List<AssignmentSubmission> findByStudentId(Long studentId);

    Optional<AssignmentSubmission> findByAssignmentIdAndStudentId(Long assignmentId, Long studentId);

    long countByAssignmentId(Long assignmentId);

    @Modifying
    @Query("delete from AssignmentSubmission s where s.assignment.course.id = :courseId")
    void deleteByCourseId(@Param("courseId") Long courseId);

    @Modifying
    @Query("delete from AssignmentSubmission s where s.student.id = :userId")
    void deleteByUserId(@Param("userId") Long userId);

    // When the grader account is deleted, clear the graded_by_id FK
    // so the submission row (and its grade) are kept but not broken.
    @Modifying
    @Query("update AssignmentSubmission s set s.gradedBy = null where s.gradedBy.id = :userId")
    void clearGradedByForUser(@Param("userId") Long userId);

    @Modifying
    void deleteByAssignmentId(Long assignmentId);
}
