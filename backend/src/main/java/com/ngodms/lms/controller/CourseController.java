package com.ngodms.lms.controller;

import com.ngodms.common.response.ApiResponse;
import com.ngodms.common.response.PagedResponse;
import com.ngodms.common.web.Paging;
import com.ngodms.lms.dto.request.CourseRequest;
import com.ngodms.lms.dto.response.CourseResponse;
import com.ngodms.lms.service.interfaces.CourseService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.Set;

/**
 * Course catalog endpoints. Reads are open to any authenticated account; creating,
 * updating and deleting requires staff (ADMIN / INSTRUCTOR) tokens.
 */
@Tag(name = "Courses", description = "Course catalog with lifecycle status, instructor assignment and child-resource counts.")
@RestController
@RequestMapping("/api/lms/courses")
@RequiredArgsConstructor
public class CourseController {

    /** Sort columns exposed to clients; anything else falls back to unsorted. */
    private static final Set<String> SORTABLE_PROPERTIES = Set.of("id", "title", "status", "createdAt", "updatedAt");

    private final CourseService courseService;

    @Operation(summary = "List courses, optionally filtered by status or keyword search, paged")
    @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "200", description = "Paged course list")
    @GetMapping
    public ResponseEntity<ApiResponse<PagedResponse<CourseResponse>>> getAllCourses(
            @Parameter(description = "Status filter: ACTIVE, DRAFT or ARCHIVED")
            @RequestParam(required = false) String status,
            @Parameter(description = "Keyword search on course title (case-insensitive); overrides status filter")
            @RequestParam(required = false) String search,
            @Parameter(description = "Zero-based page index") @RequestParam(defaultValue = "0") int page,
            @Parameter(description = "Page size, capped at 200") @RequestParam(defaultValue = "20") int size,
            @Parameter(description = "Sort as '<property>,asc|desc'; allowed: id, title, status, createdAt, updatedAt")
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

    @Operation(summary = "Fetch one course by id")
    @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "200", description = "Course found")
    @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "404", description = "No course with that id")
    @GetMapping("/{id}")
    public ResponseEntity<ApiResponse<CourseResponse>> getCourseById(@PathVariable Long id) {
        return ResponseEntity.ok(ApiResponse.success(courseService.getCourseById(id)));
    }

    @Operation(summary = "List courses taught by one instructor")
    @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "200", description = "Instructor's course list")
    @GetMapping("/instructor/{instructorId}")
    public ResponseEntity<ApiResponse<java.util.List<CourseResponse>>> getCoursesByInstructor(
            @PathVariable Long instructorId) {
        return ResponseEntity.ok(ApiResponse.success(courseService.getCoursesByInstructor(instructorId)));
    }

    @Operation(summary = "Create a course",
            description = "Rejects a duplicate title for the same instructor and any status outside "
                    + "ACTIVE / DRAFT / ARCHIVED.")
    @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "201", description = "Course created")
    @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "400", description = "Validation failed, duplicate title or unsupported status")
    @PostMapping
    @PreAuthorize("hasAnyRole('ADMIN','INSTRUCTOR')")
    public ResponseEntity<ApiResponse<CourseResponse>> createCourse(
            @Valid @RequestBody CourseRequest request) {
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(ApiResponse.success("Course created", courseService.createCourse(request)));
    }

    @Operation(summary = "Update a course",
            description = "Partial update; the duplicate-title check excludes the course itself.")
    @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "200", description = "Course updated")
    @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "400", description = "Validation failed or duplicate title")
    @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "404", description = "No course with that id")
    @PutMapping("/{id}")
    @PreAuthorize("hasAnyRole('ADMIN','INSTRUCTOR')")
    public ResponseEntity<ApiResponse<CourseResponse>> updateCourse(
            @PathVariable Long id,
            @Valid @RequestBody CourseRequest request) {
        return ResponseEntity.ok(ApiResponse.success("Course updated", courseService.updateCourse(id, request)));
    }

    @Operation(summary = "Delete a course with all dependent data",
            description = "Removes the course's quiz attempts and answers, quizzes, materials, "
                    + "enrollments, attendance records and certificates in FK-safe order.")
    @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "200", description = "Course deleted")
    @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "404", description = "No course with that id")
    @DeleteMapping("/{id}")
    @PreAuthorize("hasAnyRole('ADMIN','INSTRUCTOR')")
    public ResponseEntity<ApiResponse<Void>> deleteCourse(@PathVariable Long id) {
        courseService.deleteCourse(id);
        return ResponseEntity.ok(ApiResponse.success("Course deleted", null));
    }
}
