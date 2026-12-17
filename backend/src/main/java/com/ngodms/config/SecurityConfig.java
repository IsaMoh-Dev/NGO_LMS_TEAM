package com.ngodms.config;

import lombok.RequiredArgsConstructor;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.http.HttpMethod;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.AuthenticationProvider;
import org.springframework.security.authentication.dao.DaoAuthenticationProvider;
import org.springframework.security.config.Customizer;
import org.springframework.security.config.annotation.authentication.configuration.AuthenticationConfiguration;
import org.springframework.security.config.annotation.method.configuration.EnableMethodSecurity;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.annotation.web.configuration.EnableWebSecurity;
import org.springframework.security.config.annotation.web.configurers.AbstractHttpConfigurer;
import org.springframework.security.config.http.SessionCreationPolicy;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.web.SecurityFilterChain;
import org.springframework.security.web.authentication.UsernamePasswordAuthenticationFilter;

/**
 * Central security wiring for the JWT-secured REST API.
 *
 * This class decides only WHICH routes are public; fine-grained role rules
 * (ADMIN / INSTRUCTOR / STUDENT) live in @PreAuthorize annotations on the
 * controllers, activated by {@link EnableMethodSecurity} below.
 */
@Configuration
@EnableWebSecurity
// Enables controller-level @PreAuthorize checks such as hasRole('ADMIN').
@EnableMethodSecurity
@RequiredArgsConstructor
public class SecurityConfig {

    private final JwtAuthFilter jwtAuthFilter;
    private final UserDetailsServiceImpl userDetailsService;

    @Bean
    public SecurityFilterChain filterChain(HttpSecurity http) throws Exception {
        http
                // Stateless bearer-token API: no session cookies exist, so CSRF
                // protection is not applicable.
                .csrf(AbstractHttpConfigurer::disable)
                // Uses the CorsConfigurationSource bean from WebConfig so browser
                // preflight requests pass the security chain.
                .cors(Customizer.withDefaults())
                .authorizeHttpRequests(auth -> auth
                        // CORS preflight must always be reachable without a token.
                        .requestMatchers(HttpMethod.OPTIONS, "/**").permitAll()
                        // OpenAPI/Swagger documentation endpoints.
                        .requestMatchers("/v3/api-docs/**", "/swagger-ui/**", "/swagger-ui.html").permitAll()
                        // Certificate verification uses unguessable serial numbers.
                        .requestMatchers(HttpMethod.GET, "/api/lms/certificates/verify/**").permitAll()
                        // Only these auth endpoints are public; notably change-password
                        // (PUT /api/auth/password) requires an access token.
                        .requestMatchers(HttpMethod.POST, "/api/auth/login", "/api/auth/register",
                                "/api/auth/refresh", "/api/auth/forgot-password",
                                "/api/auth/reset-password").permitAll()
                        .anyRequest().authenticated()
                )
                // Every request must re-authenticate from its JWT; no server-side
                // session state is kept.
                .sessionManagement(session ->
                        session.sessionCreationPolicy(SessionCreationPolicy.STATELESS)
                )
                .authenticationProvider(authenticationProvider())
                // Runs the JWT filter ahead of the standard auth filter so requests
                // arrive at the authorize rules already authenticated (or not).
                .addFilterBefore(jwtAuthFilter, UsernamePasswordAuthenticationFilter.class);

        return http.build();
    }

    /** BCrypt hashing for stored password hashes and login verification. */
    @Bean
    public PasswordEncoder passwordEncoder() {
        return new BCryptPasswordEncoder();
    }

    /** Resolves users by email and checks passwords; backs the AuthenticationManager. */
    @Bean
    public AuthenticationProvider authenticationProvider() {
        DaoAuthenticationProvider provider = new DaoAuthenticationProvider(userDetailsService);
        provider.setPasswordEncoder(passwordEncoder());
        return provider;
    }

    /** Exposed for AuthService.login() to verify credentials and issue a token. */
    @Bean
    public AuthenticationManager authenticationManager(AuthenticationConfiguration config)
            throws Exception {
        return config.getAuthenticationManager();
    }
}
