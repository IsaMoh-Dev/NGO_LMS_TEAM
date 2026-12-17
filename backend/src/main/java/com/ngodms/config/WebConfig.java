package com.ngodms.config;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.web.cors.CorsConfiguration;
import org.springframework.web.cors.CorsConfigurationSource;
import org.springframework.web.cors.UrlBasedCorsConfigurationSource;

import java.util.Arrays;
import java.util.List;

/**
 * Single source of CORS truth for the API. The bean below is consumed by Spring
 * Security (SecurityConfig's ".cors(withDefaults())"), which is what lets browser
 * preflight requests pass the security filter chain.
 *
 * Allowed origins come from the "app.cors.allowed-origins" property (environment
 * override CORS_ALLOWED_ORIGINS) as a comma-separated list. The values MUST stay
 * exact origins: Spring rejects wildcard origins combined with allowCredentials.
 */
@Configuration
public class WebConfig {

    @Value("${app.cors.allowed-origins}")
    private String allowedOrigins;

    /**
     * CORS rules scoped to /api/** only. The Swagger/OpenAPI endpoints are served
     * same-origin by the browser and therefore need no CORS entry.
     *
     * allowedHeaders("*") is safe here because the origins are pinned exact hosts;
     * combining a header wildcard with wildcard ORIGINS would not be.
     */
    @Bean
    public CorsConfigurationSource corsConfigurationSource() {
        CorsConfiguration config = new CorsConfiguration();
        config.setAllowedOrigins(allowedOriginsList());
        config.setAllowedMethods(List.of("GET", "POST", "PUT", "PATCH", "DELETE", "OPTIONS"));
        config.setAllowedHeaders(List.of("*"));
        config.setAllowCredentials(true);

        UrlBasedCorsConfigurationSource source = new UrlBasedCorsConfigurationSource();
        source.registerCorsConfiguration("/api/**", config);
        return source;
    }

    /** Splits the property into clean origin values, tolerating spaces and stray commas. */
    private List<String> allowedOriginsList() {
        return Arrays.stream(allowedOrigins.split(","))
                .map(String::trim)
                .filter(s -> !s.isEmpty())
                .toList();
    }
}
