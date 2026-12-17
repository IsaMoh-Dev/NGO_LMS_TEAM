package com.ngodms.lms.repository;

import com.ngodms.lms.model.Course;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;

import java.util.List;

/**
 * Course data access, including duplicate-title checks and one grouped query that
 * returns per-course material and quiz counts for list projections.
 */
@Repository
public interface CourseRepository extends JpaRepository<Course, Long> {
    List<Course> findByStatus(String status);
    Page<Course> findByStatus(String status, Pageable pageable);
    List<Course> findByInstructorId(Long instructorId);

    /** Case-insensitive title search; used by the catalog ?search= parameter. */
    Page<Course> findByTitleContainingIgnoreCase(String keyword, Pageable pageable);

    boolean existsByTitleAndInstructorId(String title, Long instructorId);
    boolean existsByTitleAndInstructorIdAndIdNot(String title, Long instructorId, Long id);

    /**
     * One grouped query returning [courseId, materialCount, quizCount] rows,
     * used to build course lists without issuing count queries per course.
     */
    @Query("select c.id, "
            + "(select count(m) from CourseMaterial m where m.course.id = c.id), "
            + "(select count(q) from Quiz q where q.course.id = c.id) "
            + "from Course c")
    List<Object[]> countChildrenPerCourse();
}
