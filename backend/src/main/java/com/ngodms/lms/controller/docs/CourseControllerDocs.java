package com.ngodms.lms.controller.docs;

import com.ngodms.common.response.ApiResponse;
import com.ngodms.common.response.PagedResponse;
import com.ngodms.lms.dto.request.CourseRequest;
import com.ngodms.lms.dto.response.CourseResponse;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import io.swagger.v3.oas.annotations.Parameter;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestParam;

import java.util.List;

/** Swagger docs for CourseController. interface holds ONLY the
 *  @Operation/@ApiResponse annotations; CourseController implements it and
 *  springdoc reads them from the inherited methods, keeping business code
 *  clean. Tag + security scheme live in SwaggerConfig. */
@Tag(name = "Courses")
public interface CourseControllerDocs {

    @Operation(summary = "List courses — filter by status or keyword search, paged",
            description = "?search= does case-insensitive title matching and overrides ?status=.")
    @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "200", description = "Paged course list")
    ResponseEntity<ApiResponse<PagedResponse<CourseResponse>>> getAllCourses(
            @Parameter(description = "ACTIVE, DRAFT or ARCHIVED") @RequestParam(required = false) String status,
            @Parameter(description = "Keyword title search") @RequestParam(required = false) String search,
            @Parameter(description = "Zero-based page index") @RequestParam(defaultValue = "0") int page,
            @Parameter(description = "Page size, capped at 200") @RequestParam(defaultValue = "20") int size,
            @Parameter(description = "Sort as 'property,asc|desc'") @RequestParam(required = false) String sort);

    @Operation(summary = "Fetch one course by id")
    @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "200", description = "Course found")
    @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "404", description = "No course with that id")
    ResponseEntity<ApiResponse<CourseResponse>> getCourseById(@PathVariable Long id);

    @Operation(summary = "List courses taught by one instructor")
    @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "200", description = "Instructor's courses")
    ResponseEntity<ApiResponse<List<CourseResponse>>> getCoursesByInstructor(@PathVariable Long instructorId);

    @Operation(summary = "Create a course (staff only)")
    @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "201", description = "Course created")
    @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "400", description = "Validation failed, duplicate title or unsupported status")
    ResponseEntity<ApiResponse<CourseResponse>> createCourse(@RequestBody CourseRequest request);

    @Operation(summary = "Update a course (staff only)")
    @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "200", description = "Course updated")
    @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "404", description = "No course with that id")
    ResponseEntity<ApiResponse<CourseResponse>> updateCourse(@PathVariable Long id, @RequestBody CourseRequest request);

    @Operation(summary = "Delete a course with all dependent data (staff only)")
    @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "200", description = "Course deleted")
    @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "404", description = "No course with that id")
    ResponseEntity<ApiResponse<Void>> deleteCourse(@PathVariable Long id);
}
