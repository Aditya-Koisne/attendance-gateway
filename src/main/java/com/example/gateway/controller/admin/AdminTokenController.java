package com.example.gateway.controller.admin;

import com.example.gateway.config.security.JwtAuthenticationProvider;
import com.example.gateway.config.properties.JwtConfigProperties;
import com.example.gateway.model.response.ApiResponse;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

/**
 * AdminTokenController - Generates JWT tokens for dashboard authentication
 *
 * NOTE: This is DIFFERENT from Sentry API tokens (handled by SentryTokenService)
 */
@Slf4j
@RestController
@RequestMapping("/api/admin")
@RequiredArgsConstructor
public class AdminTokenController {

    private final JwtConfigProperties jwtConfig;
    private final JwtAuthenticationProvider jwtProvider;

    /**
     * Generate dashboard authentication JWT token
     * Used for securing the admin dashboard frontend
     */
    @PostMapping("/token")
    public ResponseEntity<ApiResponse<DashboardTokenResponse>> generateDashboardToken(
            @RequestParam String username,
            @RequestParam String password) {

        // Validate credentials against config
        if (!jwtConfig.getUsername().equals(username) ||
                !jwtConfig.getPassword().equals(password)) {
            return ResponseEntity.status(401)
                    .body(ApiResponse.error("Invalid credentials"));
        }

        String token = jwtProvider.generateToken(username);
        DashboardTokenResponse response = new DashboardTokenResponse(token, "Bearer", 86400);

        log.info("Dashboard JWT token issued for user: {}", username);
        return ResponseEntity.ok(ApiResponse.success(response, "Token generated"));
    }

    /**
     * Dashboard JWT Token Response
     */
    public record DashboardTokenResponse(
            String accessToken,
            String tokenType,
            long expiresIn
    ) {}
}
