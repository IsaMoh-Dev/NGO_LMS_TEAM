package com.ngodms.lms.dto.request;

import jakarta.validation.constraints.NotBlank;
import lombok.Data;

/** Add a post (message) to a discussion thread. */
@Data
public class PostRequest {

    @NotBlank(message = "Post body cannot be empty")
    private String body;
}
