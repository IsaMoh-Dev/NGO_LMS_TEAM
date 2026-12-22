package com.ngodms.lms.repository;

import com.ngodms.lms.model.Course;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;

import java.util.List;

/**
 * COURSE repository (data access layer).
 *
 * Spring Data writes the SQL FOR you. findByStatus(...) becomes
 * "SELECT * FROM course WHERE status = ?" just from the method NAME — no
 * query to write. Only countChildrenPerCourse needs a hand-written @Query.
 */
@Repository
public interface CourseRepository extends JpaRepository<Course, Long> {
    List<Course> findByStatus(String status);
    Page<Course> findByStatus(String status, Pageable pageable);
    List<Course> findByInstructorId(Long instructorId);

    /** Case-insensitive title search; used by the catalog ?search= parameter. */
    Page<Course> findByTitleContainingIgnoreCase(String keyword, Pageable pageable);

    /** Search within a specific status — keeps DRAFT/ARCHIVED hidden for students. */
    Page<Course> findByTitleContainingIgnoreCaseAndStatus(String keyword, String status, Pageable pageable);

    // Duplicate-title guard per instructor: true on create-conflict...
    boolean existsByTitleAndInstructorId(String title, Long instructorId);
    // ...and on update-conflict (IdNot excludes the row being edited itself).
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
