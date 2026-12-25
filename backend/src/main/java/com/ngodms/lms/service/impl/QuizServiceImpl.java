package com.ngodms.lms.service.impl;

import com.ngodms.common.exception.BadRequestException;
import com.ngodms.common.exception.ResourceNotFoundException;
import com.ngodms.common.response.PagedResponse;
import com.ngodms.security.SecurityUtils;
import com.ngodms.lms.dto.request.QuizAttemptRequest;
import com.ngodms.lms.dto.request.QuizQuestionRequest;
import com.ngodms.lms.dto.request.QuizOptionRequest;
import com.ngodms.lms.dto.request.QuizRequest;
import com.ngodms.lms.dto.request.QuizSubmitRequest;
import com.ngodms.lms.dto.response.QuizAttemptResponse;
import com.ngodms.lms.dto.response.QuizOptionResponse;
import com.ngodms.lms.dto.response.QuizQuestionResponse;
import com.ngodms.lms.dto.response.QuizResponse;
import com.ngodms.lms.model.Quiz;
import com.ngodms.lms.model.QuizAttempt;
import com.ngodms.lms.model.QuizAttemptAnswer;
import com.ngodms.lms.model.QuizOption;
import com.ngodms.lms.model.QuizQuestion;
import com.ngodms.lms.repository.CourseEnrollmentRepository;
import com.ngodms.lms.repository.QuizAttemptAnswerRepository;
import com.ngodms.lms.repository.QuizAttemptRepository;
import com.ngodms.lms.repository.QuizOptionRepository;
import com.ngodms.lms.repository.QuizQuestionRepository;
import com.ngodms.lms.repository.QuizRepository;
import com.ngodms.lms.service.interfaces.CourseService;
import com.ngodms.lms.service.interfaces.NotificationService;
import com.ngodms.lms.service.interfaces.QuizService;
import com.ngodms.user.model.User;
import com.ngodms.user.repository.UserRepository;
import com.ngodms.user.service.CurrentUserService;
import lombok.RequiredArgsConstructor;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Set;
import java.util.function.Function;
import java.util.stream.Collectors;

/**
 * Handles quiz authoring and grading.
 *
 * Rules enforced when creating/updating a quiz:
 *   - Each question needs at least 2 options
 *   - Exactly 1 option per question must be correct
 *   - Sum of question marks must not exceed the quiz's total marks
 *   - Question types: only SINGLE_CHOICE or TRUE_FALSE
 *
 * Rules enforced when starting an attempt:
 *   - Student must be enrolled in the quiz's course
 *   - Only 1 IN_PROGRESS attempt at a time
 *   - Retakes only allowed if quiz.retakesAllowed = true
 *
 * Rules enforced when submitting:
 *   - Attempt must still be IN_PROGRESS
 *   - Submission must happen before durationMinutes expires
 *   - Every answer is saved in QuizAttemptAnswer for auditing
 */
@Service
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class QuizServiceImpl implements QuizService {

    /**
     * Grading only supports option-based questions where exactly one option is correct.
     */
    private static final Set<String> ALLOWED_QUESTION_TYPES = Set.of("SINGLE_CHOICE", "TRUE_FALSE");

    private final QuizRepository quizRepository;
    private final QuizQuestionRepository questionRepository;
    private final QuizOptionRepository optionRepository;
    private final QuizAttemptRepository attemptRepository;
    private final QuizAttemptAnswerRepository answerRepository;
    private final CourseEnrollmentRepository enrollmentRepository;
    private final CourseService courseService;
    private final UserRepository userRepository;
    private final CurrentUserService currentUserService;
    private final NotificationService notificationService;

    @Override
    public PagedResponse<QuizResponse> getAllQuizzes(String type, Pageable pageable) {
        Page<Quiz> page = type != null
                ? quizRepository.findByType(type, pageable)
                : quizRepository.findAll(pageable);
        PagedResponse<QuizResponse> resp = new PagedResponse<>();
        resp.setContent(toListResponses(page.getContent()));
        resp.setPage(page.getNumber());
        resp.setSize(page.getSize());
        resp.setTotalElements(page.getTotalElements());
        resp.setTotalPages(page.getTotalPages());
        resp.setHasNext(page.hasNext());
        return resp;
    }

    @Override
    public List<QuizResponse> getQuizzesByCourse(Long courseId) {
        courseService.findCourseOrThrow(courseId);
        return toListResponses(quizRepository.findByCourseId(courseId));
    }
    @Override
    public QuizResponse getQuizById(Long id, boolean includeAnswerKey) {
        return detailedQuizResponse(findQuizOrThrow(id), includeAnswerKey);
    }

    @Override
    @Transactional
    public QuizResponse createQuiz(QuizRequest request) {
        Quiz quiz = buildQuiz(new Quiz(), request);

        List<QuizQuestionRequest> questions = request.getQuestions() != null
                ? request.getQuestions()
                : List.of();
        validateQuestionSet(quiz, questions);
        quiz = quizRepository.save(quiz);

        for (QuizQuestionRequest qReq : questions) {
            saveQuestion(quiz, qReq);
        }

        return detailedQuizResponse(quiz, true);
    }

    @Override
    @Transactional
    public QuizResponse updateQuiz(Long id, QuizRequest request) {
        Quiz quiz = findQuizOrThrow(id);
        buildQuiz(quiz, request);

        List<QuizQuestionRequest> questions = request.getQuestions() != null
                ? request.getQuestions()
                : List.of();
        validateQuestionSet(quiz, questions);
        quizRepository.save(quiz);

        if (request.getQuestions() != null) {
            // Earlier attempts keep their score snapshot; their persisted answer rows
            // referenced the replaced questions and are removed with them.
            answerRepository.deleteByQuizId(id);
            for (QuizQuestion q : questionRepository.findByQuizIdOrderByQuestionOrder(id)) {
                optionRepository.deleteByQuestionId(q.getId());
            }
            questionRepository.deleteByQuizId(id);

            for (QuizQuestionRequest qReq : questions) {
                saveQuestion(quiz, qReq);
            }
        }

        return detailedQuizResponse(quiz, true);
    }

    @Override
    @Transactional
    public void deleteQuiz(Long id) {
        findQuizOrThrow(id);
        answerRepository.deleteByQuizId(id);
        attemptRepository.deleteByQuizId(id);
        for (QuizQuestion q : questionRepository.findByQuizIdOrderByQuestionOrder(id)) {
            optionRepository.deleteByQuestionId(q.getId());
        }
        questionRepository.deleteByQuizId(id);
        quizRepository.deleteById(id);
    }

    @Override
    @Transactional
    public QuizAttemptResponse startAttempt(QuizAttemptRequest request) {
        Quiz quiz = findQuizOrThrow(request.getQuizId());
        User user = userRepository.findById(request.getUserId())
                .orElseThrow(() -> new ResourceNotFoundException("User", request.getUserId()));

        boolean staffInitiated = SecurityUtils.isStaff();

        if (!staffInitiated
                && !enrollmentRepository.existsByCourseIdAndUserId(
                        quiz.getCourse().getId(), user.getId())) {
            throw new BadRequestException(
                    "You must be enrolled in the quiz's course before attempting this quiz.");
        }

        List<QuizAttempt> previous = attemptRepository.findByQuizIdAndUserId(
                request.getQuizId(), request.getUserId());
        previous.stream()
                .filter(a -> "IN_PROGRESS".equals(a.getStatus()))
                .findFirst()
                .ifPresent(a -> {
                    throw new BadRequestException("User already has an in-progress attempt for this quiz");
                });
        boolean alreadyCompleted = previous.stream()
                .anyMatch(a -> !"IN_PROGRESS".equals(a.getStatus()));
        if (alreadyCompleted && !Boolean.TRUE.equals(quiz.getRetakesAllowed())) {
            throw new BadRequestException(
                    "This quiz has already been completed and retakes are not allowed.");
        }

        QuizAttempt attempt = new QuizAttempt();
        attempt.setQuiz(quiz);
        attempt.setUser(user);
        attempt.setStartedAt(LocalDateTime.now());
        attempt.setStatus("IN_PROGRESS");

        try {
            return toAttemptResponse(attemptRepository.save(attempt));
        } catch (DataIntegrityViolationException e) {
            throw new BadRequestException("User already has an in-progress attempt for this quiz");
        }
    }

    @Override
    @Transactional
    public QuizAttemptResponse submitAttempt(QuizSubmitRequest request) {
        QuizAttempt attempt = attemptRepository.findById(request.getAttemptId())
                .orElseThrow(() -> new ResourceNotFoundException("QuizAttempt", request.getAttemptId()));

        if (SecurityUtils.isStudent()) {
            User current = currentUserService.requireCurrentUser();
            if (!current.getId().equals(attempt.getUser().getId())) {
                throw new AccessDeniedException("You can only submit your own quiz attempts.");
            }
        }

        if (!"IN_PROGRESS".equals(attempt.getStatus())) {
            throw new BadRequestException("This attempt has already been submitted");
        }

        Quiz quiz = attempt.getQuiz();
        if (attempt.getStartedAt() != null && quiz.getDurationMinutes() != null
                && LocalDateTime.now().isAfter(attempt.getStartedAt().plusMinutes(quiz.getDurationMinutes()))) {
            throw new BadRequestException("The time allowed for this attempt has expired.");
        }

        Map<Long, Long> answers = request.getAnswers() != null
                ? request.getAnswers()
                : Map.of();

        List<QuizQuestion> questions = questionRepository.findByQuizIdOrderByQuestionOrder(quiz.getId());
        Map<Long, List<QuizOption>> optionsByQuestion = loadOptionsGroupedByQuestion(questions);

        BigDecimal score = BigDecimal.ZERO;
        List<QuizAttemptAnswer> answerRows = new ArrayList<>();
        for (QuizQuestion question : questions) {
            Long selectedOptionId = answers.get(question.getId());
            QuizOption selected = null;
            boolean correct = false;
            if (selectedOptionId != null) {
                selected = optionsByQuestion.getOrDefault(question.getId(), List.of()).stream()
                        .filter(o -> selectedOptionId.equals(o.getId()))
                        .findFirst()
                        .orElse(null);
                if (selected == null) {
                    throw new BadRequestException(
                            "Submitted option " + selectedOptionId + " does not belong to question "
                                    + question.getId() + ".");
                }
                correct = Boolean.TRUE.equals(selected.getIsCorrect());
                if (correct) {
                    score = score.add(question.getMarks());
                }
            }

            QuizAttemptAnswer row = new QuizAttemptAnswer();
            row.setAttempt(attempt);
            row.setQuestion(question);
            row.setSelectedOption(selected);
            row.setCorrect(correct);
            row.setSelectedAt(LocalDateTime.now());
            answerRows.add(row);
        }
        answerRepository.saveAll(answerRows);

        attempt.setSubmittedAt(LocalDateTime.now());
        attempt.setScore(score);
        attempt.setStatus("SUBMITTED");

        QuizAttemptResponse resp = toAttemptResponse(attemptRepository.save(attempt));
        // Notify the student whether they passed or failed.
        boolean passed = score.compareTo(quiz.getPassingMarks()) >= 0;
        notificationService.create(
                attempt.getUser().getId(),
                "QUIZ_SUBMITTED",
                (passed ? "Passed" : "Failed") + ": " + quiz.getTitle(),
                "Your score: " + score.stripTrailingZeros().toPlainString()
                        + "/" + quiz.getTotalMarks().stripTrailingZeros().toPlainString()
                        + ". " + (passed ? "You passed!" : "Better luck next time."),
                "/quizzes/" + quiz.getId() + "/attempts"
        );
        return resp;
    }

    @Override
    public QuizAttemptResponse getAttemptById(Long id) {
        return toAttemptResponse(attemptRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("QuizAttempt", id)));
    }

    @Override
    public List<QuizAttemptResponse> getAttemptsByUser(Long userId) {
        return attemptRepository.findByUserId(userId).stream()
                .map(this::toAttemptResponse)
                .toList();
    }

    @Override
    public List<QuizAttemptResponse> getAttemptsByQuiz(Long quizId) {
        return attemptRepository.findByQuizId(quizId).stream()
                .map(this::toAttemptResponse)
                .toList();
    }

    @Override
    public List<QuizAttemptResponse> getAllAttempts() {
        return attemptRepository.findAll().stream()
                .map(this::toAttemptResponse)
                .toList();
    }

    private Quiz buildQuiz(Quiz quiz, QuizRequest request) {
        applyPassingMarksDefault(request);
        if (request.getPassingMarks().compareTo(request.getTotalMarks()) > 0) {
            throw new BadRequestException("Passing marks cannot exceed total marks");
        }
        quiz.setCourse(courseService.findCourseOrThrow(request.getCourseId()));
        quiz.setTitle(request.getTitle());
        quiz.setDescription(request.getDescription());
        quiz.setTotalMarks(request.getTotalMarks());
        quiz.setPassingMarks(request.getPassingMarks());
        quiz.setDurationMinutes(request.getDurationMinutes());
        quiz.setRetakesAllowed(Boolean.TRUE.equals(request.getRetakesAllowed()));
        quiz.setType(request.getType() != null ? request.getType() : "QUIZ");
        quiz.setInstructions(request.getInstructions());
        if (request.getMaxAttempts() != null) quiz.setMaxAttempts(request.getMaxAttempts());
        quiz.setShuffleQuestions(Boolean.TRUE.equals(request.getShuffleQuestions()));
        return quiz;
    }

    private void applyPassingMarksDefault(QuizRequest request) {
        if (request.getPassingMarks() == null) {
            BigDecimal total = request.getTotalMarks();
            request.setPassingMarks(total.multiply(new BigDecimal("0.6")).setScale(0, RoundingMode.CEILING));
        }
    }

    private void validateQuestionSet(Quiz quiz, List<QuizQuestionRequest> questions) {
        BigDecimal sumOfMarks = questions.stream()
                .map(QuizQuestionRequest::getMarks)
                .reduce(BigDecimal.ZERO, BigDecimal::add);
        if (sumOfMarks.compareTo(quiz.getTotalMarks()) > 0) {
            throw new BadRequestException(
                    "The sum of question marks (" + sumOfMarks.stripTrailingZeros().toPlainString()
                            + ") exceeds the quiz total marks ("
                            + quiz.getTotalMarks().stripTrailingZeros().toPlainString() + ").");
        }
    }

    private void saveQuestion(Quiz quiz, QuizQuestionRequest qReq) {
        List<QuizOptionRequest> options = qReq.getOptions() != null ? qReq.getOptions() : List.of();
        if (options.size() < 2) {
            throw new BadRequestException("Each question must provide at least two options.");
        }
        long correctCount = options.stream()
                .filter(o -> Boolean.TRUE.equals(o.getIsCorrect()))
                .count();
        if (correctCount != 1) {
            throw new BadRequestException(
                    "Each question must have exactly one correct option.");
        }

        QuizQuestion question = new QuizQuestion();
        question.setQuiz(quiz);
        question.setQuestionText(qReq.getQuestionText());
        question.setQuestionType(normalizeQuestionType(qReq.getQuestionType()));
        question.setMarks(qReq.getMarks());
        question.setQuestionOrder(qReq.getQuestionOrder());
        question = questionRepository.save(question);

        for (QuizOptionRequest oReq : options) {
            QuizOption option = new QuizOption();
            option.setQuestion(question);
            option.setOptionText(oReq.getOptionText());
            option.setIsCorrect(Boolean.TRUE.equals(oReq.getIsCorrect()));
            optionRepository.save(option);
        }
    }

    private String normalizeQuestionType(String raw) {
        String normalized = raw == null ? "" : raw.trim().toUpperCase(Locale.ROOT);
        if (normalized.isBlank()) {
            return "SINGLE_CHOICE";
        }
        if (!ALLOWED_QUESTION_TYPES.contains(normalized)) {
            throw new BadRequestException(
                    "Unsupported question type: " + raw + ". Allowed values: SINGLE_CHOICE, TRUE_FALSE.");
        }
        return normalized;
    }

    private Map<Long, List<QuizOption>> loadOptionsGroupedByQuestion(List<QuizQuestion> questions) {
        if (questions.isEmpty()) {
            return Map.of();
        }
        List<Long> questionIds = questions.stream().map(QuizQuestion::getId).toList();
        return optionRepository.findByQuestionIdIn(questionIds).stream()
                .collect(Collectors.groupingBy(o -> o.getQuestion().getId()));
    }

    private Quiz findQuizOrThrow(Long id) {
        return quizRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Quiz", id));
    }

    /**
     * Builds list responses from one grouped question-count query instead of one
     * query per quiz, and never loads questions or options.
     */
    private List<QuizResponse> toListResponses(List<Quiz> quizzes) {
        Map<Long, Long> questionCounts = new HashMap<>();
        for (Object[] row : questionRepository.countPerQuiz()) {
            questionCounts.put((Long) row[0], (Long) row[1]);
        }
        return quizzes.stream()
                .map(quiz -> {
                    QuizResponse resp = baseQuizResponse(quiz);
                    resp.setQuestionCount(questionCounts
                            .getOrDefault(quiz.getId(), 0L)
                            .intValue());
                    return resp;
                })
                .toList();
    }

    private QuizResponse detailedQuizResponse(Quiz quiz, boolean includeAnswerKey) {
        QuizResponse resp = baseQuizResponse(quiz);
        List<QuizQuestion> questions = questionRepository.findByQuizIdOrderByQuestionOrder(quiz.getId());
        resp.setQuestionCount(questions.size());

        Map<Long, List<QuizOption>> optionsByQuestion = loadOptionsGroupedByQuestion(questions);
        Map<Long, QuizOption> optionById = optionsByQuestion.values().stream()
                .flatMap(List::stream)
                .collect(Collectors.toMap(QuizOption::getId, Function.identity()));

        List<QuizQuestionResponse> questionResponses = questions.stream()
                .map(q -> {
                    List<QuizOptionResponse> opts = optionsByQuestion
                            .getOrDefault(q.getId(), List.of()).stream()
                            .map(o -> {
                                QuizOptionResponse or = new QuizOptionResponse();
                                or.setId(o.getId());
                                or.setQuestionId(q.getId());
                                or.setOptionText(o.getOptionText());
                                if (includeAnswerKey) {
                                    or.setIsCorrect(o.getIsCorrect());
                                }
                                return or;
                            })
                            .toList();
                    QuizQuestionResponse qr = new QuizQuestionResponse();
                    qr.setId(q.getId());
                    qr.setQuizId(quiz.getId());
                    qr.setQuestionText(q.getQuestionText());
                    qr.setQuestionType(q.getQuestionType());
                    qr.setMarks(q.getMarks());
                    qr.setQuestionOrder(q.getQuestionOrder());
                    qr.setOptions(opts);
                    return qr;
                })
                .toList();
        resp.setQuestions(questionResponses);
        return resp;
    }

    private QuizResponse baseQuizResponse(Quiz quiz) {
        QuizResponse resp = new QuizResponse();
        resp.setId(quiz.getId());
        resp.setCourseId(quiz.getCourse().getId());
        resp.setCourseTitle(quiz.getCourse().getTitle());
        resp.setTitle(quiz.getTitle());
        resp.setDescription(quiz.getDescription());
        resp.setInstructions(quiz.getInstructions());
        resp.setTotalMarks(quiz.getTotalMarks());
        resp.setPassingMarks(quiz.getPassingMarks());
        resp.setDurationMinutes(quiz.getDurationMinutes());
        resp.setRetakesAllowed(Boolean.TRUE.equals(quiz.getRetakesAllowed()));
        resp.setMaxAttempts(quiz.getMaxAttempts());
        resp.setShuffleQuestions(quiz.isShuffleQuestions());
        resp.setType(quiz.getType());
        resp.setCreatedAt(quiz.getCreatedAt());
        return resp;
    }

    private QuizAttemptResponse toAttemptResponse(QuizAttempt a) {
        Quiz quiz = a.getQuiz();
        Boolean passed = null;
        if (a.getScore() != null) {
            passed = a.getScore().compareTo(quiz.getPassingMarks()) >= 0;
        }
        QuizAttemptResponse resp = new QuizAttemptResponse();
        resp.setId(a.getId());
        resp.setQuizId(quiz.getId());
        resp.setQuizTitle(quiz.getTitle());
        resp.setUserId(a.getUser().getId());
        resp.setUserName(a.getUser().getFullName());
        resp.setStartedAt(a.getStartedAt());
        resp.setSubmittedAt(a.getSubmittedAt());
        resp.setScore(a.getScore());
        resp.setTotalMarks(quiz.getTotalMarks());
        resp.setStatus(a.getStatus());
        resp.setPassed(passed);
        return resp;
    }
}
