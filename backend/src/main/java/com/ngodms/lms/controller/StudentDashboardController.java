package com.ngodms.lms.controller;

import com.ngodms.common.response.ApiResponse;
import com.ngodms.lms.controller.docs.StudentDashboardControllerDocs;
import com.ngodms.lms.dto.response.StudentDashboardResponse;
import com.ngodms.lms.service.interfaces.StudentDashboardService;
import com.ngodms.user.model.User;
import com.ngodms.user.service.CurrentUserService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

/**
 * Student's personal dashboard — only the caller's own data.
 *
 * The student id is always taken from the JWT (via CurrentUserService),
 * so there is no way to request another student's dashboard — no {id}
 * in the URL. Swagger docs live in StudentDashboardControllerDocs.
 */
@RestController
@RequestMapping("/api/lms/my-dashboard")
@RequiredArgsConstructor
public class StudentDashboardController implements StudentDashboardControllerDocs {

    private final StudentDashboardService dashboardService;
    private final CurrentUserService currentUserService;

    @GetMapping
    public ResponseEntity<ApiResponse<StudentDashboardResponse>> getMyDashboard() {
        User current = currentUserService.requireCurrentUser();
        return ResponseEntity.ok(ApiResponse.success(
                dashboardService.getDashboard(current.getId())));
    }
}
