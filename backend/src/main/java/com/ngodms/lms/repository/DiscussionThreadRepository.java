package com.ngodms.lms.repository;

import com.ngodms.lms.model.DiscussionThread;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.stereotype.Repository;

import java.util.List;

/**
 * DISCUSSION THREAD repository.
 *
 * Study note: findByCourseIdAndAssignmentIdIsNull returns threads that belong
 * to a course but are NOT linked to any assignment (general course threads).
 * findByCourseIdAndAssignmentId returns threads for a specific assignment.
 *
 * Both @Modifying deletes participate in the cascade chain:
 *   - deleteByCourseId: used by CourseServiceImpl when a course is deleted.
 *   - deleteByCreatedById: used by UserService when a user account is deleted.
 * Posts must be deleted BEFORE threads (children before parents).
 */
@Repository
public interface DiscussionThreadRepository extends JpaRepository<DiscussionThread, Long> {

    // All threads for a course (both general and assignment-linked).
    List<DiscussionThread> findByCourseId(Long courseId);

    // General course discussions only (no assignment link).
    List<DiscussionThread> findByCourseIdAndAssignmentIdIsNull(Long courseId);

    // Threads linked to a specific assignment.
    List<DiscussionThread> findByCourseIdAndAssignmentId(Long courseId, Long assignmentId);

    // Threads linked to any assignment of a course — used in assignment cascade delete.
    List<DiscussionThread> findByAssignmentId(Long assignmentId);

    @Modifying
    void deleteByCourseId(Long courseId);

    @Modifying
    void deleteByAssignmentId(Long assignmentId);

    @Modifying
    void deleteByCreatedById(Long userId);
}
