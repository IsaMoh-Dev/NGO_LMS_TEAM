package com.ngodms.lms.dto.response;

import lombok.Data;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;

/**
 * Personal dashboard for the logged-in student.
 * Shows their progress, upcoming deadlines, and recent grades.
 */
@Data
public class StudentDashboardResponse {

    // ── Counts ───────────────────────────────────────────────
    private long enrolledCourses;
    private long completedCourses;
    private long pendingAssignments;   // OPEN assignments with no submission yet
    private long gradedSubmissions;
    private long certificates;

    /** Attendance rate (PRESENT + LATE) across all enrolled courses, 0-100. */
    private int attendanceRate;

    // ── Upcoming assignment deadlines (next 7 days) ──────────
    private List<UpcomingDeadline> upcomingDeadlines;

    // ── Recent quiz results ──────────────────────────────────
    private List<RecentQuizResult> recentQuizResults;

    // ── Enrolled courses with progress ──────────────────────
    private List<EnrolledCourse> enrolledCourseList;

    /** An assignment that is due soon and not yet submitted. */
    @Data
    public static class UpcomingDeadline {
        private Long assignmentId;
        private String assignmentTitle;
        private Long courseId;
        private String courseTitle;
        private LocalDateTime dueDate;
    }

    /** Summary of a recently submitted quiz attempt. */
    @Data
    public static class RecentQuizResult {
        private Long attemptId;
        private String quizTitle;
        private BigDecimal score;
        private BigDecimal totalMarks;
        private Boolean passed;
        private LocalDateTime submittedAt;
    }

    /** One enrolled course with its current status and material count. */
    @Data
    public static class EnrolledCourse {
        private Long courseId;
        private String courseTitle;
        /** ENROLLED, COMPLETED or DROPPED. */
        private String enrollmentStatus;
        private long materialCount;
    }
}
