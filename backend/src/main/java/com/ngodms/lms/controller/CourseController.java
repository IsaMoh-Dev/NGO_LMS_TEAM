package com.ngodms.lms.controller;

import com.ngodms.common.response.ApiResponse;
import com.ngodms.common.response.PagedResponse;
import com.ngodms.common.web.Paging;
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
 * Course catalog — reads open to all authenticated accounts; writes require staff.
 * Swagger/OpenAPI docs live in CourseControllerDocs.
 */
@RestController
@RequestMapping("/api/lms/courses")
@RequiredArgsConstructor
public class CourseController implements CourseControllerDocs {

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
        if (search != null && !search.isBlank()) {
            courses = courseService.searchCourses(search, pageable);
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

    @GetMapping("/instructor/{instructorId}")
    public ResponseEntity<ApiResponse<List<CourseResponse>>> getCoursesByInstructor(
            @PathVariable Long instructorId) {
        return ResponseEntity.ok(ApiResponse.success(courseService.getCoursesByInstructor(instructorId)));
    }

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

    @PreAuthorize("hasAnyRole('ADMIN','INSTRUCTOR')")
    @DeleteMapping("/{id}")
    public ResponseEntity<ApiResponse<Void>> deleteCourse(@PathVariable Long id) {
        courseService.deleteCourse(id);
        return ResponseEntity.ok(ApiResponse.success("Course deleted", null));
    }
}
