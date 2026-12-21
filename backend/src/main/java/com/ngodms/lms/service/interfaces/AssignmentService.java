package com.ngodms.lms.service.interfaces;

import com.ngodms.lms.dto.request.AssignmentRequest;
import com.ngodms.lms.dto.request.GradeSubmissionRequest;
import com.ngodms.lms.dto.request.SubmissionRequest;
import com.ngodms.lms.dto.response.AssignmentResponse;
import com.ngodms.lms.dto.response.SubmissionResponse;
import org.springframework.data.domain.Pageable;
import com.ngodms.common.response.PagedResponse;
import org.springframework.web.multipart.MultipartFile;

import java.util.List;

/**
 * ASSIGNMENT service contract — authoring plus the student submission
 * and staff grading flows.
 */
public interface AssignmentService {

    PagedResponse<AssignmentResponse> getAssignmentsByCourse(Long courseId, Pageable pageable);

    AssignmentResponse getAssignmentById(Long id);

    AssignmentResponse createAssignment(AssignmentRequest request);

    AssignmentResponse updateAssignment(Long id, AssignmentRequest request);

    void deleteAssignment(Long id);

    // ── Submissions ───────────────────────────────────────────

    /** Submit or re-submit for the authenticated student (text or URL). */
    SubmissionResponse submit(Long assignmentId, Long studentId, SubmissionRequest request);

    /**
     * Upload a file as a submission. Stores the file on disk and sets fileUrl
     * to the download endpoint, then delegates to the same upsert logic as submit().
     */
    SubmissionResponse submitFile(Long assignmentId, Long studentId, MultipartFile file);

    List<SubmissionResponse> getSubmissionsByAssignment(Long assignmentId);

    List<SubmissionResponse> getSubmissionsByStudent(Long studentId);

    SubmissionResponse getMySubmission(Long assignmentId, Long studentId);

    /** Staff grade a submission. */
    SubmissionResponse grade(Long submissionId, Long gradedById, GradeSubmissionRequest request);
}
