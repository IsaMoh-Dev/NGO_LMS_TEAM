package com.ngodms.lms.service.interfaces;

import com.ngodms.common.response.PagedResponse;
import com.ngodms.lms.dto.request.QuizAttemptRequest;
import com.ngodms.lms.dto.request.QuizRequest;
import com.ngodms.lms.dto.request.QuizSubmitRequest;
import com.ngodms.lms.dto.response.QuizAttemptResponse;
import com.ngodms.lms.dto.response.QuizResponse;
import org.springframework.data.domain.Pageable;

import java.util.List;

/**
 * QUIZ service contract — authoring (CRUD), attempts (start/submit), and
 * graded-result reads. The Impl contains the exam rules: enrollment needed,
 * time limit enforcement, single-active-attempt, auto-grading.
 */
public interface QuizService {

    PagedResponse<QuizResponse> getAllQuizzes(String type, Pageable pageable);

    List<QuizResponse> getQuizzesByCourse(Long courseId);

    /**
     * @param includeAnswerKey whether per-option isCorrect markers are exposed in the response.
     *                         Only staff callers should pass true.
     */
    QuizResponse getQuizById(Long id, boolean includeAnswerKey);

    QuizResponse createQuiz(QuizRequest request);

    QuizResponse updateQuiz(Long id, QuizRequest request);

    void deleteQuiz(Long id);

    QuizAttemptResponse startAttempt(QuizAttemptRequest request);

    QuizAttemptResponse submitAttempt(QuizSubmitRequest request);

    QuizAttemptResponse getAttemptById(Long id);

    List<QuizAttemptResponse> getAttemptsByUser(Long userId);

    List<QuizAttemptResponse> getAttemptsByQuiz(Long quizId);

    List<QuizAttemptResponse> getAllAttempts();
}
