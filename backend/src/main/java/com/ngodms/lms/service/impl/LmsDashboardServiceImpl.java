package com.ngodms.lms.service.impl;

import com.ngodms.lms.dto.response.CourseResponse;
import com.ngodms.lms.dto.response.DashboardResponse;
import com.ngodms.lms.model.Course;
import com.ngodms.lms.model.Quiz;
import com.ngodms.lms.model.QuizAttempt;
import com.ngodms.lms.repository.AttendanceRepository;
import com.ngodms.lms.repository.CertificateRepository;
import com.ngodms.lms.repository.CourseEnrollmentRepository;
import com.ngodms.lms.repository.CourseMaterialRepository;
import com.ngodms.lms.repository.CourseRepository;
import com.ngodms.lms.repository.AssignmentRepository;
import com.ngodms.lms.repository.QuizAttemptRepository;
import com.ngodms.lms.repository.QuizRepository;
import com.ngodms.lms.service.interfaces.CourseService;
import com.ngodms.lms.service.interfaces.DashboardService;
import com.ngodms.user.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.util.Comparator;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * Aggregates statistics across the entire LMS for the staff dashboard.
 *
 * Performance note: some queries load all quizzes/attempts into memory.
 * This is fine for small datasets but would need pagination for large ones.
 *
 * The dashboard returns:
 *   - Course, student, instructor, material, quiz, assignment counts
 *   - attendanceRate: % of PRESENT + LATE sessions across all courses
 *   - averageCompletionRate: % of enrollments in COMPLETED status
 *   - assessmentPassRate: % of submitted quiz attempts that reached passingMarks
 *   - recentActivities: last 3 submitted quiz attempts
 */
@Service
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class LmsDashboardServiceImpl implements DashboardService {

    private final CourseService courseService;
    private final CourseRepository courseRepository;
    private final CourseMaterialRepository materialRepository;
    private final QuizRepository quizRepository;
    private final QuizAttemptRepository attemptRepository;
    private final CourseEnrollmentRepository enrollmentRepository;
    private final UserRepository userRepository;
    private final AttendanceRepository attendanceRepository;
    private final CertificateRepository certificateRepository;
    private final AssignmentRepository assignmentRepository;

    public DashboardResponse getDashboard() {
        List<CourseResponse> courses = courseService.toResponses(courseRepository.findAll());
        List<QuizAttempt> attempts = attemptRepository.findAll();
        List<Quiz> quizzes = quizRepository.findAll();

        long totalEnrollments = enrollmentRepository.count();
        long completedEnrollments = enrollmentRepository.countByStatus("COMPLETED");

        DashboardResponse resp = new DashboardResponse();
        resp.setTotalCourses(courses.size());
        resp.setActiveCourses(courses.stream().filter(c -> "ACTIVE".equals(c.getStatus())).count());
        resp.setTotalStudents(userRepository.countByRole("STUDENT"));
        resp.setTotalTeachers(userRepository.countByRole("INSTRUCTOR"));
        resp.setTotalMaterials(materialRepository.count());
        resp.setTotalQuizzes(quizzes.size());
        resp.setTotalAssignments(assignmentRepository.count());
        resp.setTotalCertificates(certificateRepository.count());

        // Attendance rate across every recorded session: PRESENT and LATE count as
        // attended; the rate is 0 until attendance data exists.
        long attendanceTotal = attendanceRepository.count();
        long attended = attendanceRepository.countByStatus("PRESENT")
                + attendanceRepository.countByStatus("LATE");
        resp.setAttendanceRate(attendanceTotal == 0 ? 0 : (int) Math.round(attended * 100.0 / attendanceTotal));
        resp.setAverageCompletionRate(
                totalEnrollments == 0 ? 0 : percent(completedEnrollments, totalEnrollments));

        List<QuizAttempt> scored = attempts.stream()
                .filter(a -> a.getScore() != null && a.getSubmittedAt() != null)
                .toList();
        // One pass over the quiz list instead of a linear search per attempt.
        Map<Long, BigDecimal> passingMarksById = new HashMap<>();
        for (Quiz quiz : quizzes) {
            passingMarksById.put(quiz.getId(), quiz.getPassingMarks());
        }
        long passedCount = scored.stream()
                .filter(a -> a.getScore().compareTo(
                        passingMarksById.getOrDefault(a.getQuiz().getId(), BigDecimal.ZERO)) >= 0)
                .count();
        resp.setAssessmentPassRate(
                scored.isEmpty() ? 0 : percent(passedCount, scored.size()));

        resp.setCourses(courses);
        resp.setRecentActivities(scored.stream()
                .sorted(Comparator.comparing(QuizAttempt::getSubmittedAt).reversed())
                .limit(3)
                .map(a -> {
                    DashboardResponse.Activity activity = new DashboardResponse.Activity();
                    activity.setTitle("Completed " + a.getQuiz().getTitle());
                    activity.setDetail(a.getUser().getFullName()
                            + " · Score " + a.getScore().stripTrailingZeros().toPlainString()
                            + "/" + a.getQuiz().getTotalMarks().stripTrailingZeros().toPlainString());
                    activity.setTimestamp(a.getSubmittedAt());
                    return activity;
                })
                .toList());
        return resp;
    }

    private int percent(long part, long total) {
        return (int) Math.round((part * 100.0) / total);
    }
}
