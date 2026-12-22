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

/** Swagger docs for QuizController. interface holds ONLY the
 *  @Operation/@ApiResponse annotations; the controller implements it and
 *  springdoc reads them from the inherited methods, keeping business code
 *  clean. Tag + security scheme live in SwaggerConfig. */
@Tag(name = "Quizzes & attempts")
public interface QuizControllerDocs {

    @Operation(summary = "List quizzes — paged, optional type filter")
    @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "200", description = "Paged quiz list")
    ResponseEntity<ApiResponse<PagedResponse<QuizResponse>>> getAllQuizzes(
            @RequestParam(required = false) String type,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "20") int size,
            @RequestParam(required = false) String sort);

    @Operation(summary = "List one course's quizzes")
    @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "200", description = "Quiz list")
    ResponseEntity<ApiResponse<List<QuizResponse>>> getByCourse(@PathVariable Long courseId);

    @Operation(summary = "Fetch one quiz — learners receive questions without the answer key")
    @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "200", description = "Quiz detail")
    @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "404", description = "No quiz with that id")
    ResponseEntity<ApiResponse<QuizResponse>> getById(@PathVariable Long id);

    @Operation(summary = "Create a quiz with questions (staff only)",
            description = "Validates: >=2 options, exactly 1 correct, marks <= total, type in {SINGLE_CHOICE, TRUE_FALSE}.")
    @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "201", description = "Quiz created")
    ResponseEntity<ApiResponse<QuizResponse>> createQuiz(@RequestBody QuizRequest request);

    @Operation(summary = "Update a quiz (staff only) — supplying questions array replaces all existing questions")
    @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "200", description = "Quiz updated")
    ResponseEntity<ApiResponse<QuizResponse>> updateQuiz(@PathVariable Long id, @RequestBody QuizRequest request);

    @Operation(summary = "Delete a quiz and all its attempts (staff only)")
    @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "200", description = "Quiz deleted")
    ResponseEntity<ApiResponse<Void>> deleteQuiz(@PathVariable Long id);

    @Operation(summary = "Start an attempt — learner must be enrolled; retake requires retakesAllowed=true")
    @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "201", description = "Attempt started")
    @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "400", description = "Not enrolled, attempt in progress or retakes disallowed")
    ResponseEntity<ApiResponse<QuizAttemptResponse>> startAttempt(@RequestBody QuizAttemptRequest request);

    @Operation(summary = "Submit an attempt — enforces duration, persists answers, returns graded result")
    @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "200", description = "Graded attempt")
    @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "400", description = "Already submitted or time expired")
    ResponseEntity<ApiResponse<QuizAttemptResponse>> submitAttempt(@RequestBody QuizSubmitRequest request);

    @Operation(summary = "List every attempt across all quizzes (staff only)")
    @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "200", description = "Attempt list")
    ResponseEntity<ApiResponse<List<QuizAttemptResponse>>> getAllAttempts();

    @Operation(summary = "Fetch one attempt — students see own only")
    @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "200", description = "Attempt found")
    ResponseEntity<ApiResponse<QuizAttemptResponse>> getAttemptById(@PathVariable Long attemptId);

    @Operation(summary = "List one learner's attempts — students see own only")
    @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "200", description = "Attempt list")
    ResponseEntity<ApiResponse<List<QuizAttemptResponse>>> getAttemptsByUser(@PathVariable Long userId);

    @Operation(summary = "List all attempts for one quiz (staff only)")
    @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "200", description = "Attempt list")
    ResponseEntity<ApiResponse<List<QuizAttemptResponse>>> getAttemptsByQuiz(@PathVariable Long quizId);
}
