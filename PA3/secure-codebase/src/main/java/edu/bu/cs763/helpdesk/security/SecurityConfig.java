/*
 * ======================================================================================
 * Language / Stack   : Java 21 · Spring Boot 3.3 · Spring Security 6 (OAuth2 resource server) · Spring Data JPA · PostgreSQL 16 · Maven · Docker
 * Tool               : Claude (Anthropic), model claude-opus-5-5, Claude Code-based agentic session
 * Prompt Summary     : "You're a security engineer hardening an existing codebase. Fix the security flaws without
 *                      adding any new features, and keep the API routes and behaviour the same." (student prompt PA3-01,
 *                      verbatim in PA3/.ai_logs/pa3-session-log.md)
 * AI Contribution    : 100% AI generated / 0% human refactored (new in PA3: C2/C4/M2: authentication on every route but health, role table, deny by default)
 * Human Modifications: None
 * Verification       : mvn -B verify (PA2 API integration tests + PA3 security tests) and smoke-test.sh against docker compose
 *                      Human review: Azmeer Hussain, 2026-12-01 - reviewed the route rules, only /actuator/health is public, each route is limited to admin or faculty_instructor, anything not listed is denied, and the rate limit filter runs after the token check
 * Confidence         : Medium
 * ======================================================================================
 */
package edu.bu.cs763.helpdesk.security;

import static org.springframework.http.HttpMethod.DELETE;
import static org.springframework.http.HttpMethod.GET;
import static org.springframework.http.HttpMethod.POST;
import static org.springframework.http.HttpMethod.PUT;

import com.fasterxml.jackson.databind.ObjectMapper;
import java.time.Clock;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.config.annotation.method.configuration.EnableMethodSecurity;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.annotation.web.configuration.EnableWebSecurity;
import org.springframework.security.config.annotation.web.configurers.AbstractHttpConfigurer;
import org.springframework.security.config.http.SessionCreationPolicy;
import org.springframework.security.oauth2.jwt.JwtDecoder;
import org.springframework.security.oauth2.server.resource.authentication.JwtAuthenticationConverter;
import org.springframework.security.oauth2.server.resource.web.authentication.BearerTokenAuthenticationFilter;
import org.springframework.security.web.SecurityFilterChain;

/**
 * C2 + C4: every route needs a valid bearer token except {@code GET /actuator/health}. The URL rules below are
 * the role table from the service context; anything not listed is denied ({@code denyAll}). Controllers repeat
 * the same rules with {@code @PreAuthorize}, and the services do the row-level checks (C5).
 *
 * <pre>
 *  GET    /api/v1/assets, /api/v1/assets/{id}         any authenticated user (catalog read/search)
 *  POST   /api/v1/assets                               admin
 *  PUT    /api/v1/assets/{id}                          admin
 *  DELETE /api/v1/assets/{id}                          admin
 *  POST   /api/v1/assets/{id}/return                   admin
 *  GET    /api/v1/assets/allocations                   admin (all) | faculty_instructor (linked courses/labs)
 *  POST   /api/v1/assets/tickets                       faculty_instructor
 *  GET    /api/v1/assets/tickets[/{id}]                admin (all) | faculty_instructor (own only)
 *  PUT    /api/v1/assets/tickets/{id}                  admin (status change) | faculty_instructor (own, PENDING)
 *  DELETE /api/v1/assets/tickets/{id}                  faculty_instructor (own, PENDING)
 *  POST   /api/v1/assets/tickets/{id}/allocate         admin
 * </pre>
 */
@Configuration
@EnableWebSecurity
@EnableMethodSecurity
public class SecurityConfig {

    static final String ADMIN = Roles.ADMIN;
    static final String FACULTY = Roles.FACULTY;

    @Bean
    public SecurityFilterChain securityFilterChain(HttpSecurity http, JwtDecoder jwtDecoder, ObjectMapper objectMapper,
                                                   @Value("${helpdesk.rate-limit.requests-per-minute:120}") int rpm)
            throws Exception {
        JsonSecurityErrorHandlers errors = new JsonSecurityErrorHandlers(objectMapper);

        JwtAuthenticationConverter authConverter = new JwtAuthenticationConverter();
        authConverter.setJwtGrantedAuthoritiesConverter(new RolesClaimConverter());
        authConverter.setPrincipalClaimName("sub");

        http
                .csrf(AbstractHttpConfigurer::disable) // stateless bearer-token API, no cookies
                .httpBasic(AbstractHttpConfigurer::disable)
                .formLogin(AbstractHttpConfigurer::disable)
                .logout(AbstractHttpConfigurer::disable)
                .sessionManagement(s -> s.sessionCreationPolicy(SessionCreationPolicy.STATELESS))
                .authorizeHttpRequests(auth -> auth
                        .requestMatchers(GET, "/actuator/health").permitAll()
                        // tickets and allocations first: "/api/v1/assets/*" would also match them
                        .requestMatchers(GET, "/api/v1/assets/allocations").hasAnyRole(ADMIN, FACULTY)
                        .requestMatchers(POST, "/api/v1/assets/tickets").hasRole(FACULTY)
                        .requestMatchers(GET, "/api/v1/assets/tickets", "/api/v1/assets/tickets/*")
                                .hasAnyRole(ADMIN, FACULTY)
                        .requestMatchers(PUT, "/api/v1/assets/tickets/*").hasAnyRole(ADMIN, FACULTY)
                        .requestMatchers(DELETE, "/api/v1/assets/tickets/*").hasRole(FACULTY)
                        .requestMatchers(POST, "/api/v1/assets/tickets/*/allocate").hasRole(ADMIN)
                        .requestMatchers(GET, "/api/v1/assets", "/api/v1/assets/*").authenticated()
                        .requestMatchers(POST, "/api/v1/assets", "/api/v1/assets/*/return").hasRole(ADMIN)
                        .requestMatchers(PUT, "/api/v1/assets/*").hasRole(ADMIN)
                        .requestMatchers(DELETE, "/api/v1/assets/*").hasRole(ADMIN)
                        .anyRequest().denyAll())
                .oauth2ResourceServer(oauth -> oauth
                        .jwt(jwt -> jwt.decoder(jwtDecoder).jwtAuthenticationConverter(authConverter))
                        .authenticationEntryPoint(errors)
                        .accessDeniedHandler(errors))
                .exceptionHandling(e -> e.authenticationEntryPoint(errors).accessDeniedHandler(errors))
                .addFilterAfter(new RateLimitFilter(rpm, objectMapper, Clock.systemUTC()),
                        BearerTokenAuthenticationFilter.class);
        return http.build();
    }
}
