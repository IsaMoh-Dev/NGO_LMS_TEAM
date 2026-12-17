package com.ngodms.backend;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.MvcResult;

import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

/**
 * Verifies the Swagger/OpenAPI setup and the JWT flow end to end against the
 * application context (H2-backed via test-classpath application.properties):
 * - the OpenAPI document is served and lists representative endpoints,
 * - the configured bearer scheme is present so Swagger UI offers Authorize,
 * - the Swagger UI page is served,
 * - login with the bootstrapped admin yields an access token,
 * - a protected endpoint rejects anonymous access and accepts the token.
 */
@SpringBootTest
@AutoConfigureMockMvc
class ApiDocsAndAuthSmokeTest {

    @Autowired
    private MockMvc mockMvc;

    @Test
    void openApiDocumentListsEndpointsAndBearerScheme() throws Exception {
        MvcResult result = mockMvc.perform(get("/v3/api-docs"))
                .andExpect(status().isOk())
                .andReturn();

        String body = result.getResponse().getContentAsString();
        assertTrue(body.contains("/api/auth/login"),
                "auth login path missing from OpenAPI doc");
        assertTrue(body.contains("/api/lms/courses"),
                "courses path missing from OpenAPI doc");
        assertTrue(body.contains("/api/lms/certificates/verify/{serialNumber}"),
                "certificate verify path missing from OpenAPI doc");
        assertTrue(body.contains("bearerAuth"),
                "bearer security scheme missing from OpenAPI doc");
    }

    @Test
    void swaggerUiPageIsServed() throws Exception {
        mockMvc.perform(get("/swagger-ui/index.html"))
                .andExpect(status().isOk());
    }

    @Test
    void protectedEndpointsRequireTokenAndAcceptAdminLogin() throws Exception {
        // Anonymous access to an admin-only endpoint: Spring Security returns 403
        // (AccessDenied) when no authentication is established under anyRequest().authenticated().
        mockMvc.perform(get("/api/users"))
                .andExpect(status().isForbidden());

        // Login as the bootstrapped admin (dev credentials from AdminBootstrap).
        String loginBody = """
                {"email":"admin@ngo.local","password":"ChangeMe1!"}
                """;
        MvcResult login = mockMvc.perform(post("/api/auth/login")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(loginBody))
                .andExpect(status().isOk())
                .andReturn();

        // Extract the access token without an injected ObjectMapper bean —
        // just parse the JSON response text directly.
        String responseJson = login.getResponse().getContentAsString();
        JsonNode envelope = new ObjectMapper().readTree(responseJson);
        String token = envelope.path("data").path("token").asText(null);
        assertNotNull(token, "login response did not carry an access token");

        // The admin-only endpoint must succeed with the token.
        mockMvc.perform(get("/api/users")
                        .header("Authorization", "Bearer " + token))
                .andExpect(status().isOk());
    }
}
