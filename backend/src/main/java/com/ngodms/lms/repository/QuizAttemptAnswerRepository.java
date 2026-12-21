package com.ngodms.lms.repository;

import com.ngodms.lms.model.QuizAttemptAnswer;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;

/**
 * QUIZ ATTEMPT ANSWER repository (each row = the option the student picked
 * for one question).
 *
 * Study note: because QuizAttemptAnswer itself has no direct column link to
 * quiz or user, these deletes reach through relationships (answer ->
 * attempt -> quiz/user) with JPQL joins — derived method names cannot do that.
 * Answers are always deleted BEFORE their attempts (children before parents),
 * or the FK constraints would reject the cascade.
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
