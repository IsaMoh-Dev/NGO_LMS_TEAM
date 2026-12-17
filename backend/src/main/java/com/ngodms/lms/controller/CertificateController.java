package com.ngodms.lms.controller;

import com.ngodms.common.response.ApiResponse;
import com.ngodms.config.SecurityUtils;
import com.ngodms.lms.dto.request.CertificateRequest;
import com.ngodms.lms.dto.response.CertificateResponse;
import com.ngodms.lms.service.interfaces.CertificateService;
import com.ngodms.user.model.User;
import com.ngodms.user.service.CurrentUserService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.List;

/**
 * Certificate endpoints. Issuance and course-wide listings are staff-only; the
 * verify endpoint is public because serials are unguessable UUIDs; learners may
 * list their own certificates only.
 */
@Tag(name = "Certificates", description = "Completion certificates with public serial-number verification.")
@SecurityRequirement(name = "bearerAuth")
@RestController
@RequestMapping("/api/lms/certificates")
@RequiredArgsConstructor
public class CertificateController {

    private final CertificateService certificateService;
    private final CurrentUserService currentUserService;

    /**
     * Issues a certificate for a completed enrollment. Staff only.
     */
    @Operation(summary = "Issue a certificate (staff only)",
            description = "Requires the learner's enrollment in COMPLETED status; one certificate per "
                    + "learner and course. The serial number is generated server-side.")
    @ApiResponses({
            @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "201", description = "Certificate issued"),
            @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "400", description = "Enrollment missing, not completed, or certificate already issued")
    })
    @PostMapping
    @PreAuthorize("hasAnyRole('ADMIN','INSTRUCTOR')")
    public ResponseEntity<ApiResponse<CertificateResponse>> issue(
            @Valid @RequestBody CertificateRequest request) {
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(ApiResponse.success("Certificate issued", certificateService.issueCertificate(request)));
    }

    /**
     * Public verification endpoint: serial numbers are unguessable UUIDs, so this can
     * be shared with employers or partners to confirm a certificate is genuine.
     */
    @Operation(summary = "Verify a certificate by serial number (public)",
            description = "Shareable link material for employers or partner NGOs; no token needed.")
    @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "200", description = "Certificate details")
    @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "404", description = "Unknown serial number")
    @GetMapping("/verify/{serialNumber}")
    public ResponseEntity<ApiResponse<CertificateResponse>> verify(@PathVariable String serialNumber) {
        return ResponseEntity.ok(ApiResponse.success(certificateService.getBySerialNumber(serialNumber)));
    }

    @Operation(summary = "List certificates issued for one course (staff only)")
    @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "200", description = "Certificate list")
    @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "403", description = "Not a staff token")
    @GetMapping("/course/{courseId}")
    @PreAuthorize("hasAnyRole('ADMIN','INSTRUCTOR')")
    public ResponseEntity<ApiResponse<List<CertificateResponse>>> getByCourse(@PathVariable Long courseId) {
        return ResponseEntity.ok(ApiResponse.success(certificateService.getCertificatesByCourse(courseId)));
    }

    /**
     * Students may only list their own certificates; staff may inspect any user.
     */
    @Operation(summary = "List one learner's certificates",
            description = "Students may only list their own certificates.")
    @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "200", description = "Certificate list")
    @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "403", description = "Student token listing another learner's certificates")
    @GetMapping("/user/{userId}")
    public ResponseEntity<ApiResponse<List<CertificateResponse>>> getByUser(@PathVariable Long userId) {
        if (SecurityUtils.isStudent()) {
            requireOwnAccount(userId);
        }
        return ResponseEntity.ok(ApiResponse.success(certificateService.getCertificatesByUser(userId)));
    }

    /**
     * The authenticated caller's own certificates.
     */
    @Operation(summary = "The caller's own certificates")
    @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "200", description = "Certificate list")
    @GetMapping("/my")
    public ResponseEntity<ApiResponse<List<CertificateResponse>>> getMyCertificates() {
        User current = currentUserService.requireCurrentUser();
        return ResponseEntity.ok(ApiResponse.success(certificateService.getCertificatesByUser(current.getId())));
    }

    private void requireOwnAccount(Long targetUserId) {
        User current = currentUserService.requireCurrentUser();
        if (!current.getId().equals(targetUserId)) {
            throw new AccessDeniedException("Students can only view their own certificates.");
        }
    }
}
