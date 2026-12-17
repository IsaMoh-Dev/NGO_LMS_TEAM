package com.ngodms.lms.repository;

import com.ngodms.lms.model.QuizAttemptAnswer;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;

/**
 * Persisted answer data access. Bulk deletes are keyed by quiz or user because the
 * owning attempt rows are deleted first in both cascade orders.
 */
@Repository
public interface QuizAttemptAnswerRepository extends JpaRepository<QuizAttemptAnswer, Long> {

    List<QuizAttemptAnswer> findByAttemptId(Long attemptId);

    @Modifying
    @Query("delete from QuizAttemptAnswer a where a.attempt.quiz.id = :quizId")
    void deleteByQuizId(@Param("quizId") Long quizId);

    @Modifying
    @Query("delete from QuizAttemptAnswer a where a.attempt.user.id = :userId")
    void deleteByUserId(@Param("userId") Long userId);
}
