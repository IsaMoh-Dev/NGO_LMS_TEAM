package com.ngodms.lms.service.impl;

import com.ngodms.lms.dto.response.StudentDashboardResponse;
import com.ngodms.lms.model.Assignment;
import com.ngodms.lms.model.CourseEnrollment;
import com.ngodms.lms.model.QuizAttempt;
import com.ngodms.lms.repository.AssignmentRepository;
import com.ngodms.lms.repository.AssignmentSubmissionRepository;
import com.ngodms.lms.repository.AttendanceRepository;
import com.ngodms.lms.repository.CertificateRepository;
import com.ngodms.lms.repository.CourseMaterialRepository;
import com.ngodms.lms.repository.CourseEnrollmentRepository;
import com.ngodms.lms.repository.QuizAttemptRepository;
import com.ngodms.lms.service.interfaces.StudentDashboardService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.Comparator;
import java.util.List;

/**
 * Assembles the student's personal dashboard from their own data only.
 *
 * Key sources:
 *   - CourseEnrollmentRepository  → which courses, what status
 *   - AssignmentRepository        → pending deadlines (via enrolled courses)
 *   - QuizAttemptRepository       → recent quiz scores
 *   - AttendanceRepository        → personal attendance rate
 *   - CertificateRepository       → earned certificates count
 */
@Service
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class StudentDashboardServiceImpl implements StudentDashboardService {

    private final CourseEnrollmentRepository enrollmentRepository;
    private final AssignmentRepository assignmentRepository;
    private final AssignmentSubmissionRepository submissionRepository;
    private final QuizAttemptRepository attemptRepository;
    private final AttendanceRepository attendanceRepository;
    private final CertificateRepository certificateRepository;
    private final CourseMaterialRepository materialRepository;

    @Override
    public StudentDashboardResponse getDashboard(Long studentId) {
        List<CourseEnrollment> enrollments = enrollmentRepository.findByUserId(studentId);

        StudentDashboardResponse resp = new StudentDashboardResponse();

        // ── Counts ────────────────────────────────────────────
        resp.setEnrolledCourses(enrollments.stream()
                .filter(e -> "ENROLLED".equals(e.getStatus())).count());
        resp.setCompletedCourses(enrollments.stream()
                .filter(e -> "COMPLETED".equals(e.getStatus())).count());
        resp.setCertificates(certificateRepository.findByUserId(studentId).size());

        long gradedSubmissions = submissionRepository.findByStudentId(studentId)
                .stream().filter(s -> "GRADED".equals(s.getStatus())).count();
        resp.setGradedSubmissions(gradedSubmissions);

        // ── Attendance rate across all enrolled courses ───────
        List<Long> enrolledCourseIds = enrollments.stream()
                .filter(e -> "ENROLLED".equals(e.getStatus()))
                .map(e -> e.getCourse().getId())
                .toList();
        long totalAttendance = enrolledCourseIds.stream()
                .mapToLong(attendanceRepository::countByCourseId).sum();
        // Count only THIS student's attendance records.
        long attended = attendanceRepository.findByUserId(studentId).stream()
                .filter(a -> "PRESENT".equals(a.getStatus()) || "LATE".equals(a.getStatus()))
                .count();
        long totalStudentAtt = attendanceRepository.findByUserId(studentId).size();
        resp.setAttendanceRate(totalStudentAtt == 0 ? 0
                : (int) Math.round(attended * 100.0 / totalStudentAtt));

        // ── Upcoming deadlines (next 7 days, not yet submitted) ────
        LocalDateTime now = LocalDateTime.now();
        LocalDateTime weekAhead = now.plusDays(7);

        List<StudentDashboardResponse.UpcomingDeadline> deadlines = enrolledCourseIds.stream()
                .flatMap(cId -> assignmentRepository.findByCourseId(cId).stream()
                        .filter(a -> "OPEN".equals(a.getStatus()))
                        .filter(a -> a.getDueDate() != null
                                && a.getDueDate().isAfter(now)
                                && a.getDueDate().isBefore(weekAhead))
                        .filter(a -> submissionRepository
                                .findByAssignmentIdAndStudentId(a.getId(), studentId)
                                .isEmpty())
                        .map(a -> toDeadline(a)))
                .sorted(Comparator.comparing(StudentDashboardResponse.UpcomingDeadline::getDueDate))
                .toList();
        resp.setUpcomingDeadlines(deadlines);
        resp.setPendingAssignments(deadlines.size());

        // ── Recent quiz results (last 5 submitted) ────────────
        List<StudentDashboardResponse.RecentQuizResult> quizResults =
                attemptRepository.findByUserId(studentId).stream()
                        .filter(a -> "SUBMITTED".equals(a.getStatus()) && a.getScore() != null)
                        .sorted(Comparator.comparing(QuizAttempt::getSubmittedAt).reversed())
                        .limit(5)
                        .map(this::toQuizResult)
                        .toList();
        resp.setRecentQuizResults(quizResults);

        // ── Enrolled course list with material count ──────────
        List<StudentDashboardResponse.EnrolledCourse> courseList = enrollments.stream()
                .map(e -> {
                    StudentDashboardResponse.EnrolledCourse ec = new StudentDashboardResponse.EnrolledCourse();
                    ec.setCourseId(e.getCourse().getId());
                    ec.setCourseTitle(e.getCourse().getTitle());
                    ec.setEnrollmentStatus(e.getStatus());
                    ec.setMaterialCount(materialRepository.countByCourseId(e.getCourse().getId()));
                    return ec;
                })
                .toList();
        resp.setEnrolledCourseList(courseList);

        return resp;
    }

    private StudentDashboardResponse.UpcomingDeadline toDeadline(Assignment a) {
        StudentDashboardResponse.UpcomingDeadline d = new StudentDashboardResponse.UpcomingDeadline();
        d.setAssignmentId(a.getId());
        d.setAssignmentTitle(a.getTitle());
        d.setCourseId(a.getCourse().getId());
        d.setCourseTitle(a.getCourse().getTitle());
        d.setDueDate(a.getDueDate());
        return d;
    }

    private StudentDashboardResponse.RecentQuizResult toQuizResult(QuizAttempt a) {
        StudentDashboardResponse.RecentQuizResult r = new StudentDashboardResponse.RecentQuizResult();
        r.setAttemptId(a.getId());
        r.setQuizTitle(a.getQuiz().getTitle());
        r.setScore(a.getScore());
        r.setTotalMarks(a.getQuiz().getTotalMarks());
        r.setPassed(a.getScore().compareTo(a.getQuiz().getPassingMarks()) >= 0);
        r.setSubmittedAt(a.getSubmittedAt());
        return r;
    }
}
