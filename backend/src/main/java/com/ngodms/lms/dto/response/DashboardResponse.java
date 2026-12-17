package com.ngodms.lms.dto.response;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

import java.time.LocalDateTime;
import java.util.List;

/**
 * Staff dashboard aggregates: catalog counts, learner/instructor totals, quiz and
 * certificate counts, and the two computed rates. Every field is derived from live
 * data; nothing is hard-coded.
 */
@Data
@Schema(description = "Aggregated staff dashboard for the LMS.")
public class DashboardResponse {

    @Schema(description = "Total courses in the catalog")
    private long totalCourses;

    @Schema(description = "Courses currently in ACTIVE status")
    private long activeCourses;

    @Schema(description = "Accounts with the STUDENT role")
    private long totalStudents;

    @Schema(description = "Accounts with the INSTRUCTOR role")
    private long totalTeachers;

    @Schema(description = "Uploaded course materials")
    private long totalMaterials;

    @Schema(description = "Quizzes across all courses")
    private long totalQuizzes;

    @Schema(description = "Total assignments across all courses")
    private long totalAssignments;

    @Schema(description = "Certificates issued")
    private long totalCertificates;

    @Schema(description = "Percentage of attendance records in PRESENT or LATE status")
    private int attendanceRate;

    @Schema(description = "Percentage of enrollments in COMPLETED status")
    private int averageCompletionRate;

    @Schema(description = "Percentage of submitted attempts that met their quiz's passing marks")
    private int assessmentPassRate;

    @Schema(description = "Course projections feeding the dashboard tables")
    private List<CourseResponse> courses;

    @Schema(description = "Three most recent submitted quiz attempts")
    private List<Activity> recentActivities;

    /** One dashboard activity-stream entry. */
    @Data
    @Schema(description = "Recent-activity entry: quiz completion event.")
    public static class Activity {

        @Schema(description = "Activity headline, e.g. 'Completed Course Quiz'")
        private String title;

        @Schema(description = "Learner and score summary")
        private String detail;

        @Schema(description = "When the activity occurred")
        private LocalDateTime timestamp;
    }
}
