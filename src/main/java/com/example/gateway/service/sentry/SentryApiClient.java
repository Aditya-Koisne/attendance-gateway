package com.example.gateway.service.sentry;

import com.example.gateway.entity.PunchEntity;
import com.fasterxml.jackson.databind.ObjectMapper;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.HttpEntity;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpMethod;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Component;
import org.springframework.web.client.RestTemplate;

import java.time.LocalDateTime;
import java.time.ZoneId;
import java.time.format.DateTimeFormatter;
import java.util.HashMap;
import java.util.Map;

/**
 * SentryClient - Sends punch data to Sentry API
 *
 * PAYLOAD STRUCTURE (as per requirement):
 * {
 *   "DeviceMacAddress": "00-17-61-12-a4-c5",
 *   "SentryGatewayMacAddress": "06-EA-56-69-D6-D8",
 *   "CID": "431",
 *   "EmpId": "431001005",
 *   "InOutStatus": "OUT",
 *   "RealDate": "27/11/2025",
 *   "RealTime": "03:15:00"
 * }
 *
 * AUTHENTICATION: Bearer token from TokenService
 */
@Slf4j
@Component
@RequiredArgsConstructor
public class SentryApiClient {

    private static final String SENTRY_API_URL = "https://sentrygateway.attendanceportal.com/api/attendance";

    private final SentryTokenService sentryTokenService;
    private final RestTemplate restTemplate;
    private final ObjectMapper objectMapper;

    // Date/Time formatters for Sentry API
    private static final DateTimeFormatter DATE_FORMATTER = DateTimeFormatter.ofPattern("dd/MM/yyyy");
    private static final DateTimeFormatter TIME_FORMATTER = DateTimeFormatter.ofPattern("HH:mm:ss");

    /**
     * Send punch record to Sentry API
     * Returns true if successful, false otherwise
     */
    public boolean sendPunch(PunchEntity punch) {
        try {
            // Get valid token
            String token = sentryTokenService.getSentryAccessToken();
            if (token == null) {
                log.error("✗ Cannot send punch - no valid Sentry token available");
                return false;
            }

            // Build payload matching required structure
            Map<String, Object> payload = buildSentryPayload(punch);

            // Create request with Bearer token
            HttpHeaders headers = new HttpHeaders();
            headers.set("Authorization", "Bearer " + token);
            headers.set("Content-Type", "application/json");

            HttpEntity<Map<String, Object>> request = new HttpEntity<>(payload, headers);

            // Send to Sentry API
            log.info("Sending punch to Sentry - EmpId: {}, Device: {}",
                    payload.get("EmpId"), payload.get("DeviceMacAddress"));

            ResponseEntity<String> response = restTemplate.exchange(
                    SENTRY_API_URL,
                    HttpMethod.POST,
                    request,
                    String.class
            );

            boolean success = response.getStatusCode().is2xxSuccessful();

            if (success) {
                log.info("✓ Successfully sent punch to Sentry - EmpId: {}", payload.get("EmpId"));
            } else {
                log.warn("✗ Failed to send punch. Status: {} Response: {}",
                        response.getStatusCode(), response.getBody());
            }

            return success;

        } catch (Exception e) {
            log.error("✗ Error sending punch to Sentry for employee: {} - Error: {}",
                    punch.getEmpId(), e.getMessage(), e);
            return false;
        }
    }

    /**
     * Build Sentry API payload from PunchEntity
     * Matches exact structure required by Sentry API
     */
    private Map<String, Object> buildSentryPayload(PunchEntity punch) {
        Map<String, Object> payload = new HashMap<>();

        // Convert timestamp to LocalDateTime in system timezone
        LocalDateTime dateTime = LocalDateTime.ofInstant(punch.getTs(), ZoneId.systemDefault());

        // Required fields matching Sentry API structure
        payload.put("DeviceMacAddress", punch.getDeviceMacAddress());
        payload.put("SentryGatewayMacAddress", punch.getSentryGatewayMacAddress());
        payload.put("CID", punch.getCid());
        payload.put("EmpId", punch.getEmpId());
        payload.put("InOutStatus", punch.getInoutStatus()); // "IN" or "OUT"
        payload.put("RealDate", DATE_FORMATTER.format(dateTime));  // "dd/MM/yyyy"
        payload.put("RealTime", TIME_FORMATTER.format(dateTime));  // "HH:mm:ss"

        return payload;
    }

    /**
     * Test connection to Sentry API
     * Useful for health checks
     */
    public boolean testConnection() {
        try {
            String token = sentryTokenService.getSentryAccessToken();
            if (token == null) {
                log.warn("Cannot test Sentry connection - no token available");
                return false;
            }

            HttpHeaders headers = new HttpHeaders();
            headers.set("Authorization", "Bearer " + token);
            HttpEntity<Void> request = new HttpEntity<>(headers);

            // Test with health endpoint or similar
            ResponseEntity<String> response = restTemplate.exchange(
                    SENTRY_API_URL.replace("/attendance", "/health"),
                    HttpMethod.GET,
                    request,
                    String.class
            );

            return response.getStatusCode().is2xxSuccessful();
        } catch (Exception e) {
            log.error("Sentry API connection test failed: {}", e.getMessage());
            return false;
        }
    }
}
