package com.plantcare.nursery_expert.Security;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.plantcare.nursery_expert.DTO.response.ApiResponse;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.http.HttpMethod;
import org.springframework.http.MediaType;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.dao.DaoAuthenticationProvider;
import org.springframework.security.config.annotation.authentication.configuration.AuthenticationConfiguration;
import org.springframework.security.config.annotation.method.configuration.EnableMethodSecurity;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.annotation.web.configuration.EnableWebSecurity;
import org.springframework.security.config.annotation.web.configurers.AbstractHttpConfigurer;
import org.springframework.security.config.http.SessionCreationPolicy;
import org.springframework.security.core.AuthenticationException;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.web.AuthenticationEntryPoint;
import org.springframework.security.web.SecurityFilterChain;
import org.springframework.security.web.authentication.UsernamePasswordAuthenticationFilter;

import java.io.IOException;

/**
 * Spring Security configuration.
 *
 * Design decisions:
 * - Stateless session (STATELESS) — JWT carries all auth state
 * - CSRF disabled — not needed for REST APIs (tokens prevent CSRF)
 * - Custom 401 entry point returns JSON instead of the default HTML redirect
 * - @EnableMethodSecurity enables @PreAuthorize on controller methods
 * - Admin-only routes are secured both here (URL pattern) and at method level
 *   for defence in depth
 */
@Configuration
@EnableWebSecurity
@EnableMethodSecurity
public class SecurityConfig {

    private final JwtAuthenticationFilter  jwtFilter;
    private final CustomUserDetailsService userDetailsService;
    private final PasswordEncoder          passwordEncoder;
    private final ObjectMapper             objectMapper;

    public SecurityConfig(JwtAuthenticationFilter  jwtFilter,
                          CustomUserDetailsService userDetailsService,
                          PasswordEncoder          passwordEncoder,
                          ObjectMapper             objectMapper) {
        this.jwtFilter          = jwtFilter;
        this.userDetailsService = userDetailsService;
        this.passwordEncoder    = passwordEncoder;
        this.objectMapper       = objectMapper;
    }

    @Bean
    public SecurityFilterChain securityFilterChain(HttpSecurity http) throws Exception {
        http
            // Disable CSRF — we use stateless JWT
            .csrf(AbstractHttpConfigurer::disable)

            // Stateless sessions — no HttpSession created
            .sessionManagement(session ->
                    session.sessionCreationPolicy(SessionCreationPolicy.STATELESS))

            // Custom 401 and 403 responses (JSON instead of redirect/HTML)
            .exceptionHandling(ex -> ex
                    .authenticationEntryPoint(customAuthEntryPoint())
                    .accessDeniedHandler(customAccessDeniedHandler()))

            // Route authorization rules
            .authorizeHttpRequests(auth -> auth
                    // Public routes
                    .requestMatchers(HttpMethod.OPTIONS, "/**").permitAll() // Allow preflight
                    .requestMatchers("/api/auth/**").permitAll()
                    .requestMatchers(HttpMethod.GET, "/files/**").permitAll()

                    // Admin-only routes (also enforced with @PreAuthorize)
                    .requestMatchers("/api/diagnoses/*/approve").hasRole("ADMIN")
                    .requestMatchers("/api/diagnoses/*/assign").hasRole("ADMIN")
                    .requestMatchers("/api/dashboard/**").hasRole("ADMIN")

                    // All other requests require authentication
                    .anyRequest().authenticated()
            )
            .cors(cors -> cors.configurationSource(corsConfigurationSource()))

            // Insert JWT filter before the default username/password filter
            .addFilterBefore(jwtFilter, UsernamePasswordAuthenticationFilter.class);

        return http.build();
    }

    /**
     * Custom 401 entry point that returns our standard ApiResponse JSON
     * instead of Spring's default HTML error page / redirect.
     */
    private AuthenticationEntryPoint customAuthEntryPoint() {
        return (HttpServletRequest request,
                HttpServletResponse response,
                AuthenticationException authException) -> {

            response.setStatus(HttpServletResponse.SC_UNAUTHORIZED);
            response.setContentType(MediaType.APPLICATION_JSON_VALUE);

            ApiResponse<Void> body = ApiResponse.error("Authentication required. Please provide a valid JWT token.");
            response.getWriter().write(objectMapper.writeValueAsString(body));
        };
    }

    /**
     * Custom 403 entry point that returns our standard ApiResponse JSON
     */
    private org.springframework.security.web.access.AccessDeniedHandler customAccessDeniedHandler() {
        return (HttpServletRequest request,
                HttpServletResponse response,
                org.springframework.security.access.AccessDeniedException accessDeniedException) -> {

            response.setStatus(HttpServletResponse.SC_FORBIDDEN);
            response.setContentType(MediaType.APPLICATION_JSON_VALUE);

            ApiResponse<Void> body = ApiResponse.error("You do not have permission to access this resource.");
            response.getWriter().write(objectMapper.writeValueAsString(body));
        };
    }

    @Bean
    public DaoAuthenticationProvider authenticationProvider() {
        DaoAuthenticationProvider provider = new DaoAuthenticationProvider();
        provider.setUserDetailsService(userDetailsService);
        provider.setPasswordEncoder(passwordEncoder);
        return provider;
    }

    @Bean
    public AuthenticationManager authenticationManager(
            AuthenticationConfiguration config) throws Exception {
        return config.getAuthenticationManager();
    }

    @Bean
    public org.springframework.web.cors.CorsConfigurationSource corsConfigurationSource() {
        org.springframework.web.cors.CorsConfiguration configuration = new org.springframework.web.cors.CorsConfiguration();
        configuration.setAllowedOrigins(java.util.List.of("*"));
        configuration.setAllowedMethods(java.util.List.of("GET", "POST", "PUT", "PATCH", "DELETE", "OPTIONS"));
        configuration.setAllowedHeaders(java.util.List.of("*"));
        org.springframework.web.cors.UrlBasedCorsConfigurationSource source = new org.springframework.web.cors.UrlBasedCorsConfigurationSource();
        source.registerCorsConfiguration("/**", configuration);
        return source;
    }
}
