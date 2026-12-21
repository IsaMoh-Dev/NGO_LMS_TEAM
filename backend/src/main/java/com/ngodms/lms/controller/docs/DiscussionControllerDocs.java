package com.ngodms.lms.controller.docs;

import com.ngodms.common.response.ApiResponse;
import com.ngodms.lms.dto.request.PostRequest;
import com.ngodms.lms.dto.request.ThreadRequest;
import com.ngodms.lms.dto.response.PostResponse;
import com.ngodms.lms.dto.response.ThreadResponse;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestParam;

import java.util.List;

/**
 * Swagger docs for DiscussionController. STUDY NOTE: interface holds ONLY the
 * @Operation/@ApiResponse annotations; the controller implements it and
 * springdoc reads them from the inherited methods, keeping business code
 * clean. Tag + security scheme live in SwaggerConfig.
 */
@Tag(name = "Discussions")
public interface DiscussionControllerDocs {

    @Operation(summary = "List all threads for a course (general + assignment-linked)",
            description = "Pass ?assignmentId= to filter to one assignment's threads only.")
    @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "200", description = "Thread list")
    ResponseEntity<ApiResponse<List<ThreadResponse>>> getThreadsByCourse(
            @PathVariable Long courseId,
            @RequestParam(required = false) Long assignmentId);

    @Operation(summary = "Get a single thread")
    @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "200", description = "Thread found")
    @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "404", description = "Thread not found")
    ResponseEntity<ApiResponse<ThreadResponse>> getThreadById(
            @PathVariable Long threadId);

    @Operation(summary = "Create a new discussion thread (any authenticated user)")
    @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "201", description = "Thread created")
    @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "400", description = "Validation error or assignment/course mismatch")
    ResponseEntity<ApiResponse<ThreadResponse>> createThread(
            @RequestBody ThreadRequest request);

    @Operation(summary = "Delete a thread — thread creator or staff only")
    @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "200", description = "Thread deleted")
    @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "403", description = "Not the thread creator")
    ResponseEntity<ApiResponse<Void>> deleteThread(
            @PathVariable Long threadId);

    @Operation(summary = "List all posts in a thread")
    @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "200", description = "Post list")
    ResponseEntity<ApiResponse<List<PostResponse>>> getPostsByThread(
            @PathVariable Long threadId);

    @Operation(summary = "Add a post/reply to a thread (any authenticated user)")
    @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "201", description = "Post added")
    ResponseEntity<ApiResponse<PostResponse>> addPost(
            @PathVariable Long threadId,
            @RequestBody PostRequest request);

    @Operation(summary = "Delete a post — post author or staff only")
    @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "200", description = "Post deleted")
    @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "403", description = "Not the post author")
    ResponseEntity<ApiResponse<Void>> deletePost(
            @PathVariable Long postId);
}
