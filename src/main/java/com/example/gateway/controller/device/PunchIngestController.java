package com.example.gateway.controller.device;

import com.example.gateway.service.ingest.EsslIngestService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@Slf4j
@RestController
@RequestMapping("/iclock")
@RequiredArgsConstructor
public class PunchIngestController {

    private final EsslIngestService esslIngestService;


    @PostMapping("/cdata")
    public ResponseEntity<String> ingestAttendance(
            @RequestParam String sn,
            @RequestBody String body) {

        try {
            log.debug("Received ESSL data for device: {}", sn);
            int inserted = esslIngestService.ingestAttlog(sn, body);
            log.info("Ingested {} records from device {}", inserted, sn);
            return ResponseEntity.ok("OK");
        } catch (Exception e) {
            log.error("Failed to ingest attendance: {}", e.getMessage(), e);
            return ResponseEntity.badRequest().body("ERROR: " + e.getMessage());
        }
    }

    @GetMapping("/heartbeat")
    public ResponseEntity<String> heartbeat() {
        return ResponseEntity.ok("OK");
    }
}
