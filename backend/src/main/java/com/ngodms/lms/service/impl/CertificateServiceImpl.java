package com.ngodms.lms.service.impl;

import com.ngodms.common.exception.BadRequestException;
import com.ngodms.common.exception.ResourceNotFoundException;
import com.ngodms.lms.dto.request.CertificateRequest;
import com.ngodms.lms.dto.response.CertificateResponse;
import com.ngodms.lms.model.Certificate;
import com.ngodms.lms.model.CourseEnrollment;
import com.ngodms.lms.repository.CertificateRepository;
import com.ngodms.lms.repository.CourseEnrollmentRepository;
import com.ngodms.lms.service.interfaces.CertificateService;
import com.ngodms.lms.service.interfaces.CourseService;
import com.ngodms.lms.service.interfaces.NotificationService;
import com.ngodms.user.model.User;
import com.ngodms.user.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;
import java.util.UUID;

/**
 * Issues certificates and handles public serial-number verification.
 *
 * Rules before issuing:
 *   1. The student must be ENROLLED in the course
 *   2. Their enrollment status must be COMPLETED
 *   3. They must not already have a certificate for this course
 *
 * The serial number is a random UUID (e.g. "a3f7-be91-...")
 * Anyone can call GET /api/lms/certificates/verify/{serial} to check if it's real.
 */
@Service
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class CertificateServiceImpl implements CertificateService {

    private final CertificateRepository certificateRepository;
    private final CourseService courseService;
    private final CourseEnrollmentRepository enrollmentRepository;
    private final UserRepository userRepository;
    private final NotificationService notificationService;

    @Override
    @Transactional
    public CertificateResponse issueCertificate(CertificateRequest request) {
        var course = courseService.findCourseOrThrow(request.getCourseId());
        User user = userRepository.findById(request.getUserId())
                .orElseThrow(() -> new ResourceNotFoundException("User", request.getUserId()));

        CourseEnrollment enrollment = enrollmentRepository
                .findByCourseIdAndUserId(request.getCourseId(), request.getUserId())
                .orElseThrow(() -> new BadRequestException(
                        "The student is not enrolled in this course."));

        if (!"COMPLETED".equals(enrollment.getStatus())) {
            throw new BadRequestException(
                    "Certificates can be issued only after the student completes the course.");
        }

        if (certificateRepository.existsByCourseIdAndUserId(request.getCourseId(), request.getUserId())) {
            throw new BadRequestException(
                    "This student already holds a certificate for this course.");
        }

        Certificate certificate = new Certificate();
        certificate.setCourse(course);
        certificate.setUser(user);
        certificate.setSerialNumber(UUID.randomUUID().toString());
        certificate.setIssuedAt(LocalDateTime.now());
        certificate.setScore(request.getScore());
        certificate.setDescription(request.getDescription());
        certificate.setGrade(request.getGrade());

        try {
            CertificateResponse resp = toResponse(certificateRepository.save(certificate));
            // Notify the student that their certificate is ready.
            notificationService.create(
                    user.getId(),
                    "CERTIFICATE_ISSUED",
                    "Certificate issued: " + course.getTitle(),
                    "Congratulations! Your certificate for \"" + course.getTitle()
                            + "\" has been issued. Serial: " + certificate.getSerialNumber(),
                    "/certificates/" + certificate.getId()
            );
            return resp;
        } catch (DataIntegrityViolationException e) {
            // Concurrent issuance attempt for the same student/course pair.
            throw new BadRequestException(
                    "This student already holds a certificate for this course.");
        }
    }

    @Override
    public CertificateResponse getCertificateById(Long id) {
        return toResponse(certificateRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Certificate", id)));
    }

    @Override
    public CertificateResponse getBySerialNumber(String serialNumber) {
        return toResponse(certificateRepository.findBySerialNumber(serialNumber)
                .orElseThrow(() -> new ResourceNotFoundException(
                        "No certificate found for serial '" + serialNumber + "'.")));
    }

    @Override
    public List<CertificateResponse> getCertificatesByCourse(Long courseId) {
        courseService.findCourseOrThrow(courseId);
        return certificateRepository.findByCourseId(courseId).stream()
                .map(this::toResponse)
                .toList();
    }

    @Override
    public List<CertificateResponse> getCertificatesByUser(Long userId) {
        return certificateRepository.findByUserId(userId).stream()
                .map(this::toResponse)
                .toList();
    }

    private CertificateResponse toResponse(Certificate c) {
        CertificateResponse resp = new CertificateResponse();
        resp.setId(c.getId());
        resp.setSerialNumber(c.getSerialNumber());
        resp.setCourseId(c.getCourse().getId());
        resp.setCourseTitle(c.getCourse().getTitle());
        resp.setUserId(c.getUser().getId());
        resp.setUserName(c.getUser().getFullName());
        resp.setIssuedAt(c.getIssuedAt());
        resp.setScore(c.getScore());
        resp.setGrade(c.getGrade());
        resp.setDescription(c.getDescription());
        return resp;
    }
}
