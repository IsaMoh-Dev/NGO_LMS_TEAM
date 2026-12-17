package com.ngodms;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;

/**
 * Entry point of the NGO learning-management backend. Bootstraps the Spring
 * context, which component-scans every module under this package (auth, user,
 * lms, config, common).
 */
@SpringBootApplication
public class BackendApplication {

    public static void main(String[] args) {
        SpringApplication.run(BackendApplication.class, args);
    }
}
