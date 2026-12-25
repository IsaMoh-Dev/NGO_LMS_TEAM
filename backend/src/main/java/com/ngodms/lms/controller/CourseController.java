package com.ngodms.lms.controller;

import com.ngodms.common.response.ApiResponse;
import com.ngodms.common.response.PagedResponse;
import com.ngodms.common.web.Paging;
import com.ngodms.config.security.SecurityUtils;
import com.ngodms.lms.controller.docs.CourseControllerDocs;
import com.ngodms.lms.dto.request.CourseRequest;
import com.ngodms.lms.dto.response.CourseResponse;
import com.ngodms.lms.service.interfaces.CourseService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;
import java.util.Set;

/**
 * COURSES controller — the "front door" of the LMS.
 *
 * a controller has ONE job — take the HTTP request, check WHO is
 * allowed to call it (@PreAuthorize), and hand the work to a service. All real
 * logic (rules, database) lives in CourseServiceImpl, never here.
 *
 * Reads (GET) are open to every logged-in account; writes (POST/PUT/DELETE)
 * require ADMIN or INSTRUCTOR. Swagger docs live in CourseControllerDocs.
 */
@RestController
@RequestMapping("/api/lms/courses")
@RequiredArgsConstructor
public class CourseController implements CourseControllerDocs {

    // Sort whitelist: users can only sort by these column names.
    // Without it, ?sort= on a random string could leak SQL errors.
    private static final Set<String> SORTABLE_PROPERTIES =
            Set.of("id", "title", "status", "createdAt", "updatedAt");

    private final CourseService courseService;

    @GetMapping
    public ResponseEntity<ApiResponse<PagedResponse<CourseResponse>>> getAllCourses(
            @RequestParam(required = false) String status,
            @RequestParam(required = false) String search,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "20") int size,
            @RequestParam(required = false) String sort) {
        var pageable = Paging.pageable(page, size, sort, SORTABLE_PROPERTIES);
        PagedResponse<CourseResponse> courses;
        // Students who don't pass ?status= always see only ACTIVE courses.
        // Staff see all statuses so they can manage DRAFT/ARCHIVED content.
        // This check runs BEFORE the search/status branch so search also respects it.
        if (status == null && SecurityUtils.isStudent()) {
            status = "ACTIVE";
        }
        // One endpoint, three behaviours: search beats status beats plain list.
        // If search is supplied AND a status was forced above, we filter by both.
        if (search != null && !search.isBlank() && status == null) {
            courses = courseService.searchCourses(search, pageable);
        } else if (search != null && !search.isBlank()) {
            // Student search: search within ACTIVE only.
            courses = courseService.searchCoursesByStatus(search, status, pageable);
        } else if (status != null) {
            courses = courseService.getCoursesByStatus(status, pageable);
        } else {
            courses = courseService.getAllCourses(pageable);
        }
        return ResponseEntity.ok(ApiResponse.success(courses));
    }

    @GetMapping("/{id}")
    public ResponseEntity<ApiResponse<CourseResponse>> getCourseById(@PathVariable Long id) {
        return ResponseEntity.ok(ApiResponse.success(courseService.getCourseById(id)));
    }

    // List all courses a specific instructor teaches.
    // Students only see ACTIVE ones — same visibility rule as the main listing.
    @GetMapping("/instructor/{instructorId}")
    public ResponseEntity<ApiResponse<List<CourseResponse>>> getCoursesByInstructor(
            @PathVariable Long instructorId) {
        List<CourseResponse> courses = courseService.getCoursesByInstructor(instructorId);
        if (SecurityUtils.isStudent()) {
            courses = courses.stream()
                    .filter(c -> "ACTIVE".equals(c.getStatus()))
                    .toList();
        }
        return ResponseEntity.ok(ApiResponse.success(courses));
    }

    // ── Staff-only writes ────────────────────────────────────
    // 201 CREATED is the correct status for "new resource was made".
    @PreAuthorize("hasAnyRole('ADMIN','INSTRUCTOR')")
    @PostMapping
    public ResponseEntity<ApiResponse<CourseResponse>> createCourse(
            @Valid @RequestBody CourseRequest request) {
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(ApiResponse.success("Course created", courseService.createCourse(request)));
    }

    @PreAuthorize("hasAnyRole('ADMIN','INSTRUCTOR')")
    @PutMapping("/{id}")
    public ResponseEntity<ApiResponse<CourseResponse>> updateCourse(
            @PathVariable Long id,
            @Valid @RequestBody CourseRequest request) {
        return ResponseEntity.ok(ApiResponse.success("Course updated", courseService.updateCourse(id, request)));
    }

    // Deleting a course also removes its materials, quizzes, attempts,
    // enrollments, attendance, certificates and assignments (service cascade).
    @PreAuthorize("hasAnyRole('ADMIN','INSTRUCTOR')")
    @DeleteMapping("/{id}")
    public ResponseEntity<ApiResponse<Void>> deleteCourse(@PathVariable Long id) {
        courseService.deleteCourse(id);
        return ResponseEntity.ok(ApiResponse.success("Course deleted", null));
    }
}
