package com.ngodms.lms.service.interfaces;

import com.ngodms.lms.dto.response.StudentDashboardResponse;

/**
 * Student-facing dashboard — personal progress data for the logged-in learner.
 * Uses the caller's id (from the JWT) so it can never return another
 * student's data, unlike the staff DashboardService which sees everyone.
 */
public interface StudentDashboardService {

    StudentDashboardResponse getDashboard(Long studentId);
}
