package com.ngodms.lms.controller.docs;

import com.ngodms.common.response.ApiResponse;
import com.ngodms.common.response.PagedResponse;
import com.ngodms.lms.dto.request.QuizAttemptRequest;
import com.ngodms.lms.dto.request.QuizRequest;
import com.ngodms.lms.dto.request.QuizSubmitRequest;
import com.ngodms.lms.dto.response.QuizAttemptResponse;
import com.ngodms.lms.dto.response.QuizResponse;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestParam;

import java.util.List;

/** All Swagger docs for QuizController. The controller stays clean — it implements this interface. */
@Tag(name = "Quizzes & attempts",
        description = "Quiz authoring, enrollment-gated attempts, grading and attempt history.")
public interface QuizControllerDocs {

    @Operation(summary = "List quizzes, optionally filtered by type, paged")
    @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "200", description = "Paged quiz list")
    ResponseEntity<ApiResponse<PagedResponse<QuizResponse>>> getAllQuizzes(
            @RequestParam(required = false) String type,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "20") int size,
            @RequestParam(required = false) String sort);

    @Operation(summary = "List one course's quizzes")
    @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "200", description = "Quiz list")
    @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "404", description = "No course with that id")
    ResponseEntity<ApiResponse<List<QuizResponse>>> getByCourse(@PathVariable Long courseId);

    @Operation(summary = "Fetch one quiz with questions",
            description = "Learners receive options without correct-answer markers; staff receive the full answer key.")
    @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "200", description = "Quiz detail")
    @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "404", description = "No quiz with that id")
    ResponseEntity<ApiResponse<QuizResponse>> getById(@PathVariable Long id);

    @Operation(summary = "Create a quiz with its questions (staff only)",
            description = "Validates: >=2 options per question, exactly 1 correct, marks <= total, type in {SINGLE_CHOICE, TRUE_FALSE}.")
    @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "201", description = "Quiz created")
    @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "400", description = "Validation failed")
    ResponseEntity<ApiResponse<QuizResponse>> createQuiz(@RequestBody QuizRequest request);

    @Operation(summary = "Update a quiz (staff only)",
            description = "Supplying questions array REPLACES all existing questions, options and answer history.")
    @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "200", description = "Quiz updated")
    @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "400", description = "Validation failed")
    @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "404", description = "No quiz with that id")
    ResponseEntity<ApiResponse<QuizResponse>> updateQuiz(
            @PathVariable Long id, @RequestBody QuizRequest request);

    @Operation(summary = "Delete a quiz and its attempts (staff only)")
    @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "200", description = "Quiz deleted")
    @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "404", description = "No quiz with that id")
    ResponseEntity<ApiResponse<Void>> deleteQuiz(@PathVariable Long id);

    @Operation(summary = "Start an attempt",
            description = "Learner must be enrolled. Only one IN_PROGRESS attempt. Retake requires retakesAllowed=true.")
    @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "201", description = "Attempt started")
    @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "400", description = "Not enrolled, attempt in progress or retakes disallowed")
    ResponseEntity<ApiResponse<QuizAttemptResponse>> startAttempt(@RequestBody QuizAttemptRequest request);

    @Operation(summary = "Submit an attempt for grading",
            description = "Enforces duration, verifies ownership, persists answers, returns graded result.")
    @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "200", description = "Graded attempt")
    @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "400", description = "Already submitted, time expired or foreign option id")
    @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "403", description = "Student submitting another learner's attempt")
    ResponseEntity<ApiResponse<QuizAttemptResponse>> submitAttempt(@RequestBody QuizSubmitRequest request);

    @Operation(summary = "List every attempt across all quizzes (staff only)")
    @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "200", description = "Attempt list")
    @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "403", description = "Not a staff token")
    ResponseEntity<ApiResponse<List<QuizAttemptResponse>>> getAllAttempts();

    @Operation(summary = "Fetch one attempt — students see own only")
    @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "200", description = "Attempt found")
    @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "403", description = "Student reading another learner's attempt")
    ResponseEntity<ApiResponse<QuizAttemptResponse>> getAttemptById(@PathVariable Long attemptId);

    @Operation(summary = "List one learner's attempts — students see own only")
    @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "200", description = "Attempt list")
    @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "403", description = "Student listing another learner's attempts")
    ResponseEntity<ApiResponse<List<QuizAttemptResponse>>> getAttemptsByUser(@PathVariable Long userId);

    @Operation(summary = "List all attempts for one quiz (staff only)")
    @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "200", description = "Attempt list")
    @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "403", description = "Not a staff token")
    ResponseEntity<ApiResponse<List<QuizAttemptResponse>>> getAttemptsByQuiz(@PathVariable Long quizId);
}
