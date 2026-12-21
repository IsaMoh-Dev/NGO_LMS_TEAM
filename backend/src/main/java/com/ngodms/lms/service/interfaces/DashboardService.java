package com.ngodms.lms.service.interfaces;

import com.ngodms.lms.dto.response.DashboardResponse;

/**
 * DASHBOARD service contract — one call returning every staff-facing count
 * (users, courses, enrollments, quizzes, assignments...).
 */
public interface DashboardService {

    DashboardResponse getDashboard();
}
