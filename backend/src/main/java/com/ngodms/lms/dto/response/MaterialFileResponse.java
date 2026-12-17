package com.ngodms.lms.dto.response;

import lombok.Getter;
import lombok.Setter;
import org.springframework.core.io.Resource;

/**
 * Payload for serving a stored course-material file, with a client-friendly
 * download filename derived from the material title.
 */
@Getter
@Setter
public class MaterialFileResponse {

    private Resource resource;
    private String fileName;
    private String extension;
}
