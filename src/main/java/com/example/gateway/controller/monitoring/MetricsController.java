package com.example.gateway.controller.monitoring;

import com.example.gateway.model.response.ApiResponse;
import com.example.gateway.model.response.MetricsResponse;
import com.example.gateway.service.monitoring.MetricsService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

/**
 * MetricsController - System and queue performance metrics
 */
@RestController
@RequestMapping("/api/metrics")
@RequiredArgsConstructor
public class MetricsController {

    private final MetricsService metricsService;

    @GetMapping
    public ResponseEntity<ApiResponse<MetricsResponse>> getMetrics() {
        MetricsResponse metrics = metricsService.getMetrics();
        return ResponseEntity.ok(ApiResponse.success(metrics, "Metrics retrieved"));
    }

    // ✅ REMOVED: /health and /healthz endpoints (moved to SystemHealthController)
}
