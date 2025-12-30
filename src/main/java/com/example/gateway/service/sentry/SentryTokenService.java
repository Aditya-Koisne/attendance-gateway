package com.example.gateway.service.sentry;

import com.example.gateway.config.properties.SentryApiProperties;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.*;
import org.springframework.stereotype.Service;
import org.springframework.util.LinkedMultiValueMap;
import org.springframework.util.MultiValueMap;
import org.springframework.web.client.RestTemplate;

import java.time.Instant;
import java.util.Map;
import java.util.concurrent.atomic.AtomicReference;

/**
 * SentryTokenService - Handles OAuth Token Generation for Sentry API
 *
 * This service manages authentication tokens for the external Sentry Attendance API.
 * Tokens are cached for 23 hours to minimize API calls.
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class SentryTokenService {

    private final SentryApiProperties sentryConfig;
    private final RestTemplate restTemplate;

    // Cached token and expiry
    private final AtomicReference<String> cachedToken = new AtomicReference<>();
    private final AtomicReference<Instant> tokenExpiry = new AtomicReference<>();

    /**
     * Get valid Sentry OAuth access token.
     * Automatically refreshes if expired or missing.
     *
     * @return Sentry API access token, or null if generation fails
     */
    public String getSentryAccessToken() {
        String token = cachedToken.get();
        Instant expiry = tokenExpiry.get();

        // Check if cached token is still valid (with 1-hour buffer)
        if (token != null && expiry != null && Instant.now().isBefore(expiry.minusSeconds(3600))) {
            log.debug("Using cached Sentry API token");
            return token;
        }

        // Generate new token
        try {
            token = generateNewSentryToken();
            if (token != null) {
                cachedToken.set(token);
                tokenExpiry.set(Instant.now().plusSeconds(sentryConfig.getTokenCacheDuration()));
                log.info("✓ New Sentry API token generated and cached");
                return token;
            }
        } catch (Exception e) {
            log.error("✗ Failed to generate Sentry API token: {}", e.getMessage());
        }

        return null;
    }

    /**
     * Generate new OAuth token from Sentry API
     */
    private String generateNewSentryToken() {
        try {
            // Prepare OAuth request body
            MultiValueMap<String, String> body = new LinkedMultiValueMap<>();
            body.add("grant_type", "password");
            body.add("username", sentryConfig.getUsername());
            body.add("password", sentryConfig.getPassword());

            // Set headers
            HttpHeaders headers = new HttpHeaders();
            headers.setContentType(MediaType.APPLICATION_FORM_URLENCODED);
            HttpEntity<MultiValueMap<String, String>> request = new HttpEntity<>(body, headers);

            // Make request
            log.info("Requesting new token from Sentry API: {}", sentryConfig.getTokenUrl());
            ResponseEntity<Map> response = restTemplate.postForEntity(
                    sentryConfig.getTokenUrl(),
                    request,
                    Map.class
            );

            if (response.getStatusCode().is2xxSuccessful() && response.getBody() != null) {
                Map<String, Object> responseBody = response.getBody();
                String accessToken = (String) responseBody.get("access_token");

                if (accessToken != null && !accessToken.isEmpty()) {
                    log.info("✓ Successfully retrieved Sentry API token");
                    return accessToken;
                } else {
                    log.warn("✗ Token response missing 'access_token' field");
                }
            } else {
                log.warn("✗ Failed to get token. Status: {}", response.getStatusCode());
            }

        } catch (Exception e) {
            log.error("✗ Error generating Sentry API token: {}", e.getMessage(), e);
        }

        return null;
    }

    /**
     * Invalidate cached token (useful for testing or forced refresh)
     */
    public void invalidateToken() {
        cachedToken.set(null);
        tokenExpiry.set(null);
        log.info("Sentry API token cache invalidated");
    }

    /**
     * Test if token generation is working
     */
    public boolean testTokenGeneration() {
        String token = getSentryAccessToken();
        return token != null && !token.isEmpty();
    }
}
