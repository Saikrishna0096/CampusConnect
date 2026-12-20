
package com.campusconnect.config;

import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.http.SessionCreationPolicy;
import org.springframework.security.web.SecurityFilterChain;
import org.springframework.security.web.authentication.UsernamePasswordAuthenticationFilter;
import org.springframework.web.filter.OncePerRequestFilter;

import org.springframework.web.cors.CorsConfiguration;
import org.springframework.web.cors.CorsConfigurationSource;
import org.springframework.web.cors.UrlBasedCorsConfigurationSource;

import java.io.IOException;
import java.util.List;

@Configuration
public class SecurityConfig {

    @Bean
    public SecurityFilterChain securityFilterChain(HttpSecurity http)
            throws Exception {

        http
                .csrf(csrf -> csrf.disable())
                .cors(cors -> {})
                .sessionManagement(session -> session
                        .sessionCreationPolicy(SessionCreationPolicy.IF_REQUIRED)
                )
                .authorizeHttpRequests(auth -> auth
                        .anyRequest().permitAll()
                )
                .addFilterBefore(
                        new AdminSessionFilter(),
                        UsernamePasswordAuthenticationFilter.class
                );

        return http.build();
    }

    // Check admin session before allowing admin operations
    private static class AdminSessionFilter extends OncePerRequestFilter {

        @Override
        protected boolean shouldNotFilter(HttpServletRequest request) {

            String path = request.getRequestURI();
            String method = request.getMethod();

            // Allow CORS preflight requests
            if ("OPTIONS".equalsIgnoreCase(method)) {
                return true;
            }

            // Admin login must be accessible without an existing session
            if ("/api/admin/login".equals(path)) {
                return true;
            }

            // All other admin API endpoints require admin login
            if (path.startsWith("/api/admin/")) {
                return false;
            }

            // Viewing jobs is public, but changing jobs requires admin login
            if (path.equals("/api/jobs") ||
                    path.startsWith("/api/jobs/")) {

                return !List.of("POST", "PUT", "DELETE")
                        .contains(method);
            }

            return true;
        }

        @Override
        protected void doFilterInternal(
                HttpServletRequest request,
                HttpServletResponse response,
                FilterChain filterChain)
                throws ServletException, IOException {

            HttpSession session = request.getSession(false);

            boolean isAdmin = session != null
                    && session.getAttribute("adminId") != null
                    && "ADMIN".equals(session.getAttribute("userRole"));

            if (!isAdmin) {
                response.setStatus(HttpServletResponse.SC_UNAUTHORIZED);
                response.setContentType("application/json");
                response.getWriter().write(
                        "{\"message\":\"Admin login required.\"}"
                );
                return;
            }

            filterChain.doFilter(request, response);
        }
    }

    @Bean
    public CorsConfigurationSource corsConfigurationSource() {

        CorsConfiguration configuration = new CorsConfiguration();

        configuration.setAllowedOrigins(
                List.of(
                        "http://localhost:63342",
                        "http://127.0.0.1:5500",
                        "https://campusconnect-2-lnzd.onrender.com"
                )
        );

        configuration.setAllowedMethods(
                List.of("GET", "POST", "PUT", "DELETE", "OPTIONS")
        );

        configuration.setAllowedHeaders(List.of("*"));
        configuration.setAllowCredentials(true);

        UrlBasedCorsConfigurationSource source =
                new UrlBasedCorsConfigurationSource();

        source.registerCorsConfiguration("/**", configuration);

        return source;
    }
}
