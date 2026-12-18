package com.ngodms.lms.controller.docs;

import com.ngodms.common.response.ApiResponse;
import com.ngodms.lms.dto.response.DashboardResponse;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.http.ResponseEntity;

/** All Swagger docs for LmsDashboardController. The controller stays clean — it implements this interface. */
@Tag(name = "Dashboard",
        description = "Aggregated LMS statistics and recent activity for staff.")
@SecurityRequirement(name = "bearerAuth")
public interface LmsDashboardControllerDocs {

    @Operation(summary = "Fetch dashboard aggregates (staff only)",
            description = "Returns course/student/instructor counts, quiz pass rate, "
                    + "attendance rate, completion rate, certificate count and recent activity.")
    @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "200", description = "Dashboard metrics")
    @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "403", description = "Not a staff token")
    ResponseEntity<ApiResponse<DashboardResponse>> getDashboard();
}
