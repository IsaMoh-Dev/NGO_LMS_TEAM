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
 * ══════════════════════════════════════════════════════════
 * ALL Swagger / OpenAPI configuration lives here — nowhere else.
 *
 *  What this file does:
 *   1. Declares the global Bearer JWT security scheme (bearerAuth).
 *   2. Defines every API tag with its display name and description.
 *   3. Sets the API title, version and description shown in Swagger UI.
 *
 *  What lives in the docs/ interfaces:
 *   @Operation and @ApiResponse annotations on individual endpoints.
 *   These cannot be moved here because springdoc reads them from the
 *   method declaration, not from a configuration class.
 *
 *  Swagger UI : http://localhost:8080/swagger-ui.html
 *  OpenAPI JSON: http://localhost:8080/v3/api-docs
 * ══════════════════════════════════════════════════════════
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
                // Apply the scheme globally — every endpoint shows the padlock in Swagger UI.
                .addSecurityItem(new SecurityRequirement().addList(BEARER_SCHEME))
                .tags(apiTags());
    }

    // ── API metadata ──────────────────────────────────────────────────────────

    private Info apiInfo() {
        return new Info()
                .title("NGO Learning Management System API")
                .version("1.0.0")
                .description("REST API for NGO course delivery.\n\n"
                        + "**How to authenticate in Swagger UI:**\n"
                        + "1. Call `POST /api/auth/login` with your email and password.\n"
                        + "2. Copy the `token` value from the response.\n"
                        + "3. Click **Authorize** at the top, paste the token, click **Authorize**.\n\n"
                        + "All responses use the `ApiResponse` envelope "
                        + "`{success, message, data, timestamp}`.")
                .contact(new Contact().name("NGO DMS Team"));
    }

    // ── Security scheme ───────────────────────────────────────────────────────

    private SecurityScheme bearerScheme() {
        return new SecurityScheme()
                .name(BEARER_SCHEME)
                .type(SecurityScheme.Type.HTTP)
                .scheme("bearer")
                .bearerFormat("JWT")
                .description("Paste the ACCESS token returned by POST /api/auth/login. "
                        + "Refresh tokens only work at POST /api/auth/refresh.");
    }

    // ── Tag definitions ───────────────────────────────────────────────────────
    // Every controller's tag is declared here with a description.
    // The @Tag(name=...) annotations on the docs interfaces reference these names.

    private List<Tag> apiTags() {
        return List.of(
                tag("Authentication",
                        "Login, STUDENT self-registration, token refresh, password reset and change."),
                tag("My profile",
                        "Read and update your own profile. Available to every authenticated role."),
                tag("Users (admin)",
                        "ADMIN-only account and role management. Valid roles: ADMIN, INSTRUCTOR, STUDENT."),
                tag("Courses",
                        "Course catalog with lifecycle status (ACTIVE/DRAFT/ARCHIVED), "
                                + "instructor assignment and child-resource counts."),
                tag("Enrollments",
                        "Course enrollment lifecycle: enroll, complete, drop, re-enroll."),
                tag("Course materials",
                        "Upload, browse and download course resources. "
                                + "File downloads are enrollment-gated for learners."),
                tag("Quizzes & attempts",
                        "Quiz authoring, enrollment-gated attempts, grading and attempt history."),
                tag("Assignments",
                        "Assignment lifecycle, student submissions and staff grading."),
                tag("Attendance",
                        "Session-by-session attendance records and course attendance rates."),
                tag("Certificates",
                        "Completion certificates with public serial-number verification."),
                tag("Dashboard",
                        "Aggregated LMS statistics and recent activity for staff (ADMIN/INSTRUCTOR).")
        );
    }

    private Tag tag(String name, String description) {
        return new Tag().name(name).description(description);
    }
}
