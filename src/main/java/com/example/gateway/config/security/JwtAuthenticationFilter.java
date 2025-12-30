package com.example.gateway.config.security;

import com.example.gateway.security.JwtUtil;
import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.annotation.Lazy;
import org.springframework.lang.NonNull;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.web.authentication.WebAuthenticationDetailsSource;
import org.springframework.stereotype.Component;
import org.springframework.web.filter.OncePerRequestFilter;

import java.io.IOException;

@Slf4j
@Component
public class JwtAuthenticationFilter extends OncePerRequestFilter {

    private final JwtUtil jwtUtil;
    private final UserDetailsService userDetailsService;

    @Autowired
    public JwtAuthenticationFilter(
            JwtUtil jwtUtil,
            @Lazy UserDetailsService userDetailsService
    ) {
        this.jwtUtil = jwtUtil;
        this.userDetailsService = userDetailsService;
    }

    @Override
    protected void doFilterInternal(
            @NonNull HttpServletRequest request,
            @NonNull HttpServletResponse response,
            @NonNull FilterChain filterChain
    ) throws ServletException, IOException {

        final String requestPath = request.getRequestURI();
        final String authHeader = request.getHeader("Authorization");

        log.debug("Processing request: {} {}", request.getMethod(), requestPath);
        log.debug("Authorization header present: {}", authHeader != null);

        // ✅ ADD: Log the actual header value
        if (authHeader != null) {
            log.debug("Authorization header value: {}", authHeader.substring(0, Math.min(50, authHeader.length())));
        }

        // Skip JWT validation for public endpoints
        if (requestPath.startsWith("/api/auth") ||
                requestPath.startsWith("/api/ingest") ||
                requestPath.equals("/actuator/health")) {
            log.debug("Public endpoint - skipping JWT validation: {}", requestPath);
            filterChain.doFilter(request, response);
            return;
        }

        // Skip if no Bearer token
        if (authHeader == null || !authHeader.startsWith("Bearer ")) {
            log.warn("No Bearer token found for protected endpoint: {} (header: {})",
                    requestPath, authHeader != null ? "present but invalid format" : "missing");
            filterChain.doFilter(request, response);
            return;
        }

        try {
            final String jwt = authHeader.substring(7);
            final String username = jwtUtil.extractUsername(jwt);

            log.debug("JWT token found for user: {}", username);

            // Validate token and set authentication
            if (username != null && SecurityContextHolder.getContext().getAuthentication() == null) {
                UserDetails userDetails = userDetailsService.loadUserByUsername(username);

                if (jwtUtil.validateToken(jwt, userDetails)) {
                    UsernamePasswordAuthenticationToken authToken = new UsernamePasswordAuthenticationToken(
                            userDetails,
                            null,
                            userDetails.getAuthorities()
                    );
                    authToken.setDetails(new WebAuthenticationDetailsSource().buildDetails(request));
                    SecurityContextHolder.getContext().setAuthentication(authToken);
                    log.info("✓ JWT validated successfully for user: {}", username);
                } else {
                    log.warn("✗ JWT validation failed for user: {}", username);
                }
            }
        } catch (Exception e) {
            log.error("✗ JWT processing error: {}", e.getMessage(), e);
        }

        filterChain.doFilter(request, response);
    }
}
