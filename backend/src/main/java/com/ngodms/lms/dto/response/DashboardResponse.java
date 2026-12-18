package com.ngodms.lms.dto.response;

import lombok.Data;

import java.time.LocalDateTime;
import java.util.List;

/**
 * Staff dashboard aggregates. Every field is derived from live data at request time.
 */
@Data
public class DashboardResponse {
    private long totalCourses;
    private long activeCourses;
    private long totalStudents;
    private long totalTeachers;
    private long totalMaterials;
    private long totalQuizzes;
    private long totalAssignments;
    private long totalCertificates;
    /** Percentage of attendance records in PRESENT or LATE status. */
    private int attendanceRate;
    /** Percentage of enrollments in COMPLETED status. */
    private int averageCompletionRate;
    /** Percentage of submitted attempts that met their quiz's passing marks. */
    private int assessmentPassRate;
    private List<CourseResponse> courses;
    private List<Activity> recentActivities;

    /** One dashboard activity-stream entry (quiz completion event). */
    @Data
    public static class Activity {
        private String title;
        private String detail;
        private LocalDateTime timestamp;
    }
}
