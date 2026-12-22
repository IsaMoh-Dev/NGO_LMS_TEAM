package com.ngodms.lms.controller.docs;

import com.ngodms.common.response.ApiResponse;
import com.ngodms.lms.dto.response.DashboardResponse;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.http.ResponseEntity;

/** Swagger docs for LmsDashboardController. interface holds ONLY the
 *  @Operation/@ApiResponse annotations; the controller implements it and
 *  springdoc reads them from the inherited methods, keeping business code
 *  clean. Tag + security scheme live in SwaggerConfig. */
@Tag(name = "Dashboard")
public interface LmsDashboardControllerDocs {

    @Operation(summary = "Fetch staff dashboard — course/student counts, rates and recent activity")
    @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "200", description = "Dashboard metrics")
    @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "403", description = "Not a staff token")
    ResponseEntity<ApiResponse<DashboardResponse>> getDashboard();
}
