package com.example.gateway.controller.device;

import com.example.gateway.model.response.ApiResponse;
import com.example.gateway.service.ingest.HikvisionIngestService;
import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

/**
 * HikvisionIngestController - Receives attendance events from Hikvision devices
 */
@Slf4j
@RestController
@RequestMapping("/api/devices/hikvision")
@RequiredArgsConstructor
public class HikvisionIngestController {

    private final HikvisionIngestService hikvisionIngestService;
    private final ObjectMapper objectMapper;

    @PostMapping("/events")
    public ResponseEntity<ApiResponse<IngestResponse>> receiveEvents(
            @RequestParam(required = false) String sn,
            @RequestParam(required = false) String serialNumber,
            @RequestBody String body) {

        String deviceSn = sn != null ? sn : serialNumber;

        if (deviceSn == null || deviceSn.isBlank()) {
            return ResponseEntity.badRequest()
                    .body(ApiResponse.error("Missing sn or serialNumber parameter"));
        }

        try {
            log.info("Received Hikvision events for device: {}", deviceSn);
            JsonNode eventsNode = objectMapper.readTree(body);
            int inserted = hikvisionIngestService.ingestHikvisionEvents(deviceSn, eventsNode);

            IngestResponse response = new IngestResponse(inserted, "events ingested");
            return ResponseEntity.ok(ApiResponse.success(response, "Events processed"));

        } catch (Exception e) {
            log.error("Failed to process Hikvision events: {}", e.getMessage(), e);
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body(ApiResponse.error("Processing failed: " + e.getMessage()));
        }
    }

    /**
     * Endpoint readiness check (renamed from /health)
     */
    @GetMapping("/ready")
    public ResponseEntity<String> ready() {
        return ResponseEntity.ok("Hikvision endpoint ready");
    }

    public record IngestResponse(int count, String message) {}
}
