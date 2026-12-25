package com.ngodms.lms.controller;

import com.ngodms.common.response.ApiResponse;
import com.ngodms.config.swagger.CertificateControllerDocs;
import com.ngodms.lms.dto.request.CertificateRequest;
import com.ngodms.lms.dto.response.CertificateResponse;
import com.ngodms.lms.service.impl.CertificatePdfService;
import com.ngodms.lms.service.interfaces.CertificateService;
import com.ngodms.user.model.User;
import com.ngodms.user.service.CurrentUserService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ContentDisposition;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

/**
 * CERTIFICATES controller — proof of course completion.
 *
 * every certificate carries a unique SERIAL NUMBER (e.g.
 * NGO-2026-000042). The /verify/{serial} endpoint is PUBLIC — anyone can
 * check a certificate is real without logging in, which is the whole point
 * of a certificate. Students can read only their own certificates.
 * Swagger docs live in CertificateControllerDocs.
 */
@RestController
@RequestMapping("/api/lms/certificates")
@RequiredArgsConstructor
public class CertificateController implements CertificateControllerDocs {

    private final CertificateService certificateService;
    private final CurrentUserService currentUserService;
    private final CertificatePdfService pdfService;

    // Issue rules live in the service: enrollment must be COMPLETED and
    // the student must not already hold a certificate for that course.
    @PreAuthorize("hasAnyRole('ADMIN','INSTRUCTOR')")
    @PostMapping
    public ResponseEntity<ApiResponse<CertificateResponse>> issue(
            @Valid @RequestBody CertificateRequest request) {
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(ApiResponse.success("Certificate issued",
                        certificateService.issueCertificate(request)));
    }

    // PUBLIC endpoint (no @PreAuthorize): employers/NGOs verify a serial
    // number. Unknown serials return 404 through GlobalExceptionHandler.
    @GetMapping("/verify/{serialNumber}")
    public ResponseEntity<ApiResponse<CertificateResponse>> verify(
            @PathVariable String serialNumber) {
        return ResponseEntity.ok(ApiResponse.success(
                certificateService.getBySerialNumber(serialNumber)));
    }

    @PreAuthorize("hasAnyRole('ADMIN','INSTRUCTOR')")
    @GetMapping("/course/{courseId}")
    public ResponseEntity<ApiResponse<List<CertificateResponse>>> getByCourse(
            @PathVariable Long courseId) {
        return ResponseEntity.ok(ApiResponse.success(
                certificateService.getCertificatesByCourse(courseId)));
    }

    // Students read only their own certificates; staff read any list.
    @GetMapping("/user/{userId}")
    public ResponseEntity<ApiResponse<List<CertificateResponse>>> getByUser(
            @PathVariable Long userId) {
        currentUserService.requireOwnAccountOrStaff(userId, "certificates");
        return ResponseEntity.ok(ApiResponse.success(
                certificateService.getCertificatesByUser(userId)));
    }

    @GetMapping("/my")
    public ResponseEntity<ApiResponse<List<CertificateResponse>>> getMyCertificates() {
        User current = currentUserService.requireCurrentUser();
        return ResponseEntity.ok(ApiResponse.success(
                certificateService.getCertificatesByUser(current.getId())));
    }

    // PDF download — builds a landscape A4 certificate in memory and streams bytes.
    // Student can only download their own; staff can download any.
    @GetMapping("/{id}/download")
    public ResponseEntity<byte[]> downloadPdf(@PathVariable Long id) {
        CertificateResponse cert = certificateService.getCertificateById(id);
        currentUserService.requireOwnAccountOrStaff(cert.getUserId(), "certificates");
        byte[] pdf = pdfService.generatePdf(id);
        HttpHeaders headers = new HttpHeaders();
        headers.setContentType(MediaType.APPLICATION_PDF);
        headers.setContentDisposition(ContentDisposition.attachment()
                .filename("certificate-" + cert.getSerialNumber() + ".pdf")
                .build());
        return new ResponseEntity<>(pdf, headers, HttpStatus.OK);
    }
}
