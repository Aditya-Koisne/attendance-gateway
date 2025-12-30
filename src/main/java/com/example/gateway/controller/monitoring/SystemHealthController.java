package com.example.gateway.controller.monitoring;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RestController;

import javax.sql.DataSource;
import java.sql.Connection;
import java.util.LinkedHashMap;
import java.util.Map;

/**
 * SystemHealthController - Centralized system health monitoring
 *
 * Provides health check endpoints for monitoring and orchestration tools
 */
@Slf4j
@RestController
@RequiredArgsConstructor
public class SystemHealthController {

    private final DataSource dataSource;

    /**
     * Detailed health check with database status
     * Used by monitoring dashboards
     */
    @GetMapping("/health")
    public ResponseEntity<Map<String, Object>> health() {
        Map<String, Object> response = new LinkedHashMap<>();
        response.put("status", "UP");
        response.put("timestamp", System.currentTimeMillis());
        response.put("application", "attendance-gateway");

        // Check database connection
        try (Connection conn = dataSource.getConnection()) {
            response.put("database", conn.isValid(2) ? "UP" : "DOWN");
        } catch (Exception e) {
            response.put("database", "DOWN");
            response.put("databaseError", e.getMessage());
            log.error("Database health check failed", e);
        }

        return ResponseEntity.ok(response);
    }

    /**
     * Simple health check for Kubernetes liveness/readiness probes
     */
    @GetMapping("/healthz")
    public ResponseEntity<String> healthz() {
        return ResponseEntity.ok("OK");
    }
}
