package com.ngodms.lms.controller.docs;

import com.ngodms.common.response.ApiResponse;
import com.ngodms.lms.dto.response.DashboardResponse;
import io.swagger.v3.oas.annotations.Operation;
import org.springframework.http.ResponseEntity;

/** Swagger documentation for LmsDashboardController. Tag and security scheme are defined in SwaggerConfig. */
public interface LmsDashboardControllerDocs {

    @Operation(summary = "Fetch staff dashboard — course/student counts, rates and recent activity")
    @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "200", description = "Dashboard metrics")
    @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "403", description = "Not a staff token")
    ResponseEntity<ApiResponse<DashboardResponse>> getDashboard();
}
