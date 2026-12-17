package com.ngodms.lms.service.interfaces;

import com.ngodms.common.response.PagedResponse;
import com.ngodms.lms.dto.request.CourseRequest;
import com.ngodms.lms.dto.response.CourseResponse;
import com.ngodms.lms.model.Course;
import org.springframework.data.domain.Pageable;

import java.util.List;

public interface CourseService {

    PagedResponse<CourseResponse> getAllCourses(Pageable pageable);

    PagedResponse<CourseResponse> getCoursesByStatus(String status, Pageable pageable);

    /** Free-text search on course title (case-insensitive). */
    PagedResponse<CourseResponse> searchCourses(String keyword, Pageable pageable);

    List<CourseResponse> getCoursesByInstructor(Long instructorId);

    CourseResponse getCourseById(Long id);

    CourseResponse createCourse(CourseRequest request);

    CourseResponse updateCourse(Long id, CourseRequest request);

    void deleteCourse(Long id);

    Course findCourseOrThrow(Long id);

    CourseResponse toResponse(Course course);

    List<CourseResponse> toResponses(List<Course> courses);
}
