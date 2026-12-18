package com.ngodms.lms.controller;

import com.ngodms.common.response.ApiResponse;
import com.ngodms.config.SecurityUtils;
import com.ngodms.lms.controller.docs.CertificateControllerDocs;
import com.ngodms.lms.dto.request.CertificateRequest;
import com.ngodms.lms.dto.response.CertificateResponse;
import com.ngodms.lms.service.interfaces.CertificateService;
import com.ngodms.user.model.User;
import com.ngodms.user.service.CurrentUserService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

/**
 * Certificate issuance, listing and public serial verification.
 * Swagger/OpenAPI docs live in CertificateControllerDocs.
 */
@RestController
@RequestMapping("/api/lms/certificates")
@RequiredArgsConstructor
public class CertificateController implements CertificateControllerDocs {

    private final CertificateService certificateService;
    private final CurrentUserService currentUserService;

    @PreAuthorize("hasAnyRole('ADMIN','INSTRUCTOR')")
    @PostMapping
    public ResponseEntity<ApiResponse<CertificateResponse>> issue(
            @Valid @RequestBody CertificateRequest request) {
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(ApiResponse.success("Certificate issued",
                        certificateService.issueCertificate(request)));
    }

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

    @GetMapping("/user/{userId}")
    public ResponseEntity<ApiResponse<List<CertificateResponse>>> getByUser(
            @PathVariable Long userId) {
        if (SecurityUtils.isStudent()) requireOwnAccount(userId);
        return ResponseEntity.ok(ApiResponse.success(
                certificateService.getCertificatesByUser(userId)));
    }

    @GetMapping("/my")
    public ResponseEntity<ApiResponse<List<CertificateResponse>>> getMyCertificates() {
        User current = currentUserService.requireCurrentUser();
        return ResponseEntity.ok(ApiResponse.success(
                certificateService.getCertificatesByUser(current.getId())));
    }

    private void requireOwnAccount(Long targetUserId) {
        User current = currentUserService.requireCurrentUser();
        if (!current.getId().equals(targetUserId)) {
            throw new AccessDeniedException("Students can only view their own certificates.");
        }
    }
}
