package com.ngodms.lms.controller.docs;

import com.ngodms.common.response.ApiResponse;
import com.ngodms.lms.dto.request.CertificateRequest;
import com.ngodms.lms.dto.response.CertificateResponse;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestBody;

import java.util.List;

/** All Swagger docs for CertificateController. The controller stays clean — it implements this interface. */
@Tag(name = "Certificates",
        description = "Completion certificates with public serial-number verification.")
@SecurityRequirement(name = "bearerAuth")
public interface CertificateControllerDocs {

    @Operation(summary = "Issue a certificate (staff only)",
            description = "Requires COMPLETED enrollment. One certificate per learner per course.")
    @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "201", description = "Certificate issued")
    @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "400", description = "Enrollment missing, not completed or already issued")
    ResponseEntity<ApiResponse<CertificateResponse>> issue(@RequestBody CertificateRequest request);

    @Operation(summary = "Verify a certificate by serial number (public)",
            description = "No token needed. Share this link with employers or partners.")
    @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "200", description = "Certificate details")
    @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "404", description = "Unknown serial number")
    ResponseEntity<ApiResponse<CertificateResponse>> verify(@PathVariable String serialNumber);

    @Operation(summary = "List certificates for one course (staff only)")
    @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "200", description = "Certificate list")
    @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "403", description = "Not a staff token")
    ResponseEntity<ApiResponse<List<CertificateResponse>>> getByCourse(@PathVariable Long courseId);

    @Operation(summary = "List one learner's certificates — students see own only")
    @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "200", description = "Certificate list")
    @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "403", description = "Student listing another learner's certificates")
    ResponseEntity<ApiResponse<List<CertificateResponse>>> getByUser(@PathVariable Long userId);

    @Operation(summary = "The caller's own certificates")
    @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "200", description = "Certificate list")
    ResponseEntity<ApiResponse<List<CertificateResponse>>> getMyCertificates();
}
