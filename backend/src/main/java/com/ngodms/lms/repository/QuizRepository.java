package com.ngodms.lms.repository;

import com.ngodms.lms.model.Quiz;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;

import java.util.List;

/**
 * QUIZ repository.
 *
 * Study note: long countByCourseId exists only for the DASHBOARD count —
 * counting rows in SQL is far faster than loading quizzes into Java
 * and calling .size() on the list.
 */
@Repository
public interface QuizRepository extends JpaRepository<Quiz, Long> {
    List<Quiz> findByCourseId(Long courseId);
    List<Quiz> findByType(String type);
    Page<Quiz> findByType(String type, Pageable pageable);
    long countByCourseId(Long courseId);

    @Modifying
    void deleteByCourseId(Long courseId);
}
