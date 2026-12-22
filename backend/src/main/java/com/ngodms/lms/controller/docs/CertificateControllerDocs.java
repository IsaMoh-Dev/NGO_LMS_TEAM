package com.ngodms.lms.controller.docs;

import com.ngodms.common.response.ApiResponse;
import com.ngodms.lms.dto.request.CertificateRequest;
import com.ngodms.lms.dto.response.CertificateResponse;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestBody;

import java.util.List;

/** Swagger docs for CertificateController. Interface holds only
 *  @Operation/@ApiResponse; controller implements it; tag + security in SwaggerConfig. */
@Tag(name = "Certificates")
public interface CertificateControllerDocs {

    @Operation(summary = "Issue a certificate (staff only) — requires COMPLETED enrollment, one per learner per course")
    @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "201", description = "Certificate issued")
    @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "400", description = "Enrollment missing, not completed or already issued")
    ResponseEntity<ApiResponse<CertificateResponse>> issue(@RequestBody CertificateRequest request);

    @Operation(summary = "Verify a certificate by serial number — public endpoint, no token needed")
    @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "200", description = "Certificate details")
    @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "404", description = "Unknown serial number")
    ResponseEntity<ApiResponse<CertificateResponse>> verify(@PathVariable String serialNumber);

    @Operation(summary = "List certificates for one course (staff only)")
    @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "200", description = "Certificate list")
    ResponseEntity<ApiResponse<List<CertificateResponse>>> getByCourse(@PathVariable Long courseId);

    @Operation(summary = "List one learner's certificates — students see own only")
    @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "200", description = "Certificate list")
    ResponseEntity<ApiResponse<List<CertificateResponse>>> getByUser(@PathVariable Long userId);

    @Operation(summary = "The caller's own certificates")
    @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "200", description = "Certificate list")
    ResponseEntity<ApiResponse<List<CertificateResponse>>> getMyCertificates();

    @Operation(summary = "Download a certificate as a PDF file — students download their own only")
    @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "200", description = "PDF bytes (application/pdf)")
    @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "403", description = "Not your certificate")
    @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "404", description = "Certificate not found")
    ResponseEntity<byte[]> downloadPdf(@PathVariable Long id);
}
