package com.ngodms.lms.controller;

import com.ngodms.common.response.ApiResponse;
import com.ngodms.lms.dto.response.DashboardResponse;
import com.ngodms.lms.service.interfaces.DashboardService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

/**
 * Staff dashboard endpoint. Restricted to ADMIN / INSTRUCTOR tokens because the
 * payload aggregates learner names, scores and completion data.
 */
@Tag(name = "Dashboard", description = "Aggregated LMS statistics and recent activity for staff.")
@RestController
@RequestMapping("/api/lms/dashboard")
@RequiredArgsConstructor
@PreAuthorize("hasAnyRole('ADMIN','INSTRUCTOR')")
public class LmsDashboardController {

    private final DashboardService dashboardService;

    @Operation(summary = "Fetch dashboard aggregates (staff only)")
    @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "200", description = "Dashboard metrics")
    @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "403", description = "Not a staff token")
    @GetMapping
    public ResponseEntity<ApiResponse<DashboardResponse>> getDashboard() {
        return ResponseEntity.ok(ApiResponse.success(dashboardService.getDashboard()));
    }
}
