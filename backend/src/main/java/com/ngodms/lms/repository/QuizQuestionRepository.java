package com.ngodms.lms.repository;

import com.ngodms.lms.model.QuizQuestion;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;

import java.util.List;

/**
 * QUIZ QUESTION repository.
 *
 * Study note: questions belong to exactly one quiz and are deleted with it.
 * The grouped countPerQuiz projection feeds quiz list responses without
 * loading any question rows (avoids the N+1 query problem).
 */
@Repository
public interface QuizQuestionRepository extends JpaRepository<QuizQuestion, Long> {

    // OrderByQuestionOrder keeps questions in the author's intended order.
    List<QuizQuestion> findByQuizIdOrderByQuestionOrder(Long quizId);

    @Modifying
    void deleteByQuizId(Long quizId);

    /**
     * One grouped query returning [quizId, questionCount] rows, used to build
     * list responses without loading (or counting per) each quiz's questions.
     */
    @Query("select qq.quiz.id, count(qq) from QuizQuestion qq group by qq.quiz.id")
    List<Object[]> countPerQuiz();
}
