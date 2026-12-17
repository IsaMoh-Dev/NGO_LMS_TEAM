package com.ngodms.lms.repository;

import com.ngodms.lms.model.QuizAttempt;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.stereotype.Repository;

import java.util.List;

/**
 * Attempt data access. The List-returning finder for quiz+user is deliberate:
 * retake-enabled quizzes accumulate multiple attempts, so an Optional finder would
 * break on the second row.
 */
@Repository
public interface QuizAttemptRepository extends JpaRepository<QuizAttempt, Long> {
    List<QuizAttempt> findByQuizId(Long quizId);
    List<QuizAttempt> findByUserId(Long userId);
    List<QuizAttempt> findByQuizIdAndUserId(Long quizId, Long userId);
    List<QuizAttempt> findByQuizIdAndStatus(Long quizId, String status);

    @Modifying
    void deleteByQuizId(Long quizId);

    @Modifying
    void deleteByUserId(Long userId);
}
