package com.ngodms.config;

import io.swagger.v3.oas.models.Components;
import io.swagger.v3.oas.models.OpenAPI;
import io.swagger.v3.oas.models.info.Info;
import io.swagger.v3.oas.models.security.SecurityRequirement;
import io.swagger.v3.oas.models.security.SecurityScheme;
import io.swagger.v3.oas.models.servers.Server;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import java.util.List;

/**
 * springdoc/OpenAPI metadata for the API explorer (Swagger UI at /swagger-ui.html,
 * raw specification at /v3/api-docs).
 *
 * Two things are configured here that controller scanning cannot infer:
 * - Human-readable API title/description shown in Swagger UI.
 * - The "bearerAuth" JWT scheme: once defined and attached as a global security
 *   requirement, Swagger UI shows the Authorize button, a token pasted there is
 *   sent as "Authorization: Bearer <token>" on protected endpoint try-outs, and
 *   every secured endpoint is marked with a padlock.
 */
@Configuration
public class OpenApiConfig {

    private static final String SECURITY_SCHEME_NAME = "bearerAuth";

    @Bean
    public OpenAPI ngoLmsOpenApi() {
        final String schemeDefinition =
                "Enter the ACCESS token returned by POST /api/auth/login (the value of \"token\"). "
                        + "Refresh tokens only work at POST /api/auth/refresh.";

        return new OpenAPI()
                .info(new Info()
                        .title("NGO Learning Management System API")
                        .description(
                                "REST API for NGO course delivery: authentication, user management, "
                                        + "courses, enrollments, materials (with file upload/download), quizzes "
                                        + "and graded attempts, attendance tracking, certificates with public "
                                        + "serial verification, and a staff dashboard. All responses use the "
                                        + "ApiResponse envelope {success, message, data, timestamp}.")
                        .version("1.0.0"))
                .servers(List.of(new Server().url("/").description("Current host")))
                .components(new Components().addSecuritySchemes(SECURITY_SCHEME_NAME,
                        new SecurityScheme()
                                .name(SECURITY_SCHEME_NAME)
                                .type(SecurityScheme.Type.HTTP)
                                .scheme("bearer")
                                .bearerFormat("JWT")
                                .description(schemeDefinition)))
                .addSecurityItem(new SecurityRequirement().addList(SECURITY_SCHEME_NAME));
    }
}
