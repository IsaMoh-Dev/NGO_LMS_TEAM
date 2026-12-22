package com.ngodms.lms.controller.docs;

import com.ngodms.common.response.ApiResponse;
import com.ngodms.lms.dto.response.StudentDashboardResponse;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.http.ResponseEntity;

/** Swagger docs for StudentDashboardController. Interface holds only
 *  @Operation/@ApiResponse; controller implements it; tag + security in SwaggerConfig. */
@Tag(name = "My dashboard")
public interface StudentDashboardControllerDocs {

    @Operation(summary = "Student's personal dashboard — enrollments, deadlines, quiz results, attendance")
    @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "200", description = "Dashboard data")
    ResponseEntity<ApiResponse<StudentDashboardResponse>> getMyDashboard();
}
