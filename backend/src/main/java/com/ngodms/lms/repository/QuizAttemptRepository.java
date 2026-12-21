package com.ngodms.lms.repository;

import com.ngodms.lms.model.QuizAttempt;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.stereotype.Repository;

import java.util.List;

/**
 * QUIZ ATTEMPT repository (one row = one student sitting one quiz).
 *
 * Study note: the List-returning finder for quiz+user is deliberate:
 * retake-enabled quizzes accumulate multiple attempts, so an Optional finder would
 * break on the second row.
 *
 * The @Modifying deletes participate in BOTH cascade chains — deleting a
 * quiz removes its attempts, and deleting a USER removes that person's whole
 * attempt history (answers are wiped first by QuizAttemptAnswerRepository).
 */
@Repository
public interface QuizAttemptRepository extends JpaRepository<QuizAttempt, Long> {
    List<QuizAttempt> findByQuizId(Long quizId);
    List<QuizAttempt> findByUserId(Long userId);
    List<QuizAttempt> findByQuizIdAndUserId(Long quizId, Long userId);

    @Modifying
    void deleteByQuizId(Long quizId);

    @Modifying
    void deleteByUserId(Long userId);
}
