package com.ngodms.lms.service.interfaces;

import com.ngodms.lms.dto.request.CertificateRequest;
import com.ngodms.lms.dto.response.CertificateResponse;

import java.util.List;

/**
 * CERTIFICATE service contract — issuance guarded by a COMPLETED enrollment,
 * one certificate per course+student, serial-number verification, listings.
 */
public interface CertificateService {

    /**
     * Issues a certificate for a completed enrollment. The student must have a
     * COMPLETED enrollment in the course, and only one certificate per course and
     * student is allowed.
     */
    CertificateResponse issueCertificate(CertificateRequest request);

    CertificateResponse getCertificateById(Long id);

    CertificateResponse getBySerialNumber(String serialNumber);

    List<CertificateResponse> getCertificatesByCourse(Long courseId);

    List<CertificateResponse> getCertificatesByUser(Long userId);
}
