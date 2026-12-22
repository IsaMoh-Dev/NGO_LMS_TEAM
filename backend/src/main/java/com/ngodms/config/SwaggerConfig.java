package com.ngodms.config;

import io.swagger.v3.oas.models.Components;
import io.swagger.v3.oas.models.OpenAPI;
import io.swagger.v3.oas.models.info.Contact;
import io.swagger.v3.oas.models.info.Info;
import io.swagger.v3.oas.models.security.SecurityRequirement;
import io.swagger.v3.oas.models.security.SecurityScheme;
import io.swagger.v3.oas.models.servers.Server;
import io.swagger.v3.oas.models.tags.Tag;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import java.util.List;

/**
 * All Swagger / OpenAPI configuration lives here.
 *
 *  - API title, version and description shown in Swagger UI.
 *  - bearerAuth JWT scheme — enables the Authorize button.
 *  - All 11 tag definitions (name + description per controller group).
 *
 * Per-endpoint docs (@Operation, @ApiResponse) live in the controller docs/
 * interfaces because springdoc requires them on the method declaration.
 *
 * Swagger UI  : http://localhost:8080/swagger-ui.html
 * OpenAPI JSON: http://localhost:8080/v3/api-docs
 */
@Configuration
public class SwaggerConfig {

    private static final String BEARER_SCHEME = "bearerAuth";

    @Bean
    public OpenAPI openAPI() {
        return new OpenAPI()
                .info(apiInfo())
                .servers(List.of(new Server().url("/").description("Current host")))
                .components(new Components().addSecuritySchemes(BEARER_SCHEME, bearerScheme()))
                .addSecurityItem(new SecurityRequirement().addList(BEARER_SCHEME)) // padlock on every endpoint
                .tags(apiTags());
    }

    private Info apiInfo() {
        return new Info()
                .title("NGO Learning Management System API")
                .version("1.0.0")
                .description("**How to authenticate:**\n"
                        + "1. Call `POST /api/auth/login`.\n"
                        + "2. Copy the `token` from the response.\n"
                        + "3. Click **Authorize**, paste the token.\n\n"
                        + "All responses: `{success, message, data, timestamp}`.")
                .contact(new Contact().name("NGO DMS Team"));
    }

    // JWT Bearer scheme — paste the access token from /api/auth/login.
    private SecurityScheme bearerScheme() {
        return new SecurityScheme()
                .name(BEARER_SCHEME)
                .type(SecurityScheme.Type.HTTP)
                .scheme("bearer")
                .bearerFormat("JWT")
                .description("ACCESS token from POST /api/auth/login. "
                        + "Refresh tokens only work at POST /api/auth/refresh.");
    }

    // One tag per controller; names must match the @Tag(name=...) in the docs interfaces.
    private List<Tag> apiTags() {
        return List.of(
                tag("Authentication",    "Login, register, token refresh, password reset."),
                tag("My profile",        "Read and update your own profile."),
                tag("Users (admin)",     "ADMIN-only account and role management."),
                tag("Courses",           "Course catalog — status, instructor, search."),
                tag("Enrollments",       "Enroll, complete, drop and re-enroll."),
                tag("Course materials",  "Upload, browse and download course files."),
                tag("Quizzes & attempts","Quiz authoring, attempts and grading."),
                tag("Assignments",       "Assignments, student submissions and grading."),
                tag("Attendance",        "Session attendance records and rates."),
                tag("Certificates",      "Issue and publicly verify completion certificates."),
                tag("Dashboard",         "Aggregated stats for ADMIN and INSTRUCTOR."),
                tag("My dashboard",      "Personal progress dashboard for the logged-in student."),
                tag("Discussions",       "Course and assignment discussion threads and posts."),
                tag("Notifications",     "In-app alerts — deadlines, grades, certificates and enrollments.")
        );
    }

    private Tag tag(String name, String description) {
        return new Tag().name(name).description(description);
    }
}
