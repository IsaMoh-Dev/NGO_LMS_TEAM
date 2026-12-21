package com.ngodms.lms.controller;

import com.ngodms.common.response.ApiResponse;
import com.ngodms.lms.controller.docs.LmsDashboardControllerDocs;
import com.ngodms.lms.dto.response.DashboardResponse;
import com.ngodms.lms.service.interfaces.DashboardService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

/**
 * STAFF DASHBOARD controller — one endpoint returning all counts.
 *
 * Study note: @PreAuthorize on the CLASS applies to every method inside,
 * a shorter way to guard a read-only stats endpoint. The numbers themselves
 * are assembled in LmsDashboardServiceImpl.
 * Swagger docs live in LmsDashboardControllerDocs.
 */
@RestController
@RequestMapping("/api/lms/dashboard")
@RequiredArgsConstructor
@PreAuthorize("hasAnyRole('ADMIN','INSTRUCTOR')")
public class LmsDashboardController implements LmsDashboardControllerDocs {

    private final DashboardService dashboardService;

    @GetMapping
    public ResponseEntity<ApiResponse<DashboardResponse>> getDashboard() {
        return ResponseEntity.ok(ApiResponse.success(dashboardService.getDashboard()));
    }
}
