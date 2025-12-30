package com.example.gateway.service.ingest;

import com.example.gateway.entity.PunchEntity;
import com.example.gateway.repo.PunchBatchInserter;
import com.example.gateway.repo.PunchRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import java.time.Instant;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.List;

/**
 * IngestService - Process incoming attendance data from devices
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class EsslIngestService {

    private final PunchRepository punchRepo;
    private final PunchBatchInserter batchInserter;

    // Date/Time formatters for parsing
    private static final DateTimeFormatter DATE_FORMATTER = DateTimeFormatter.ofPattern("dd/MM/yyyy");
    private static final DateTimeFormatter TIME_FORMATTER = DateTimeFormatter.ofPattern("HH:mm:ss");

    /**
     * Ingest attendance log data from ESSL devices
     */
    public int ingestAttlog(String sn, String rawData) {
        return processEsslData(sn, rawData);
    }

    /**
     * Process ESSL format data
     * Format: EmpCode,Timestamp,InOutMode,VerifyMode
     */
    public int processEsslData(String sn, String rawData) {
        List<PunchEntity> punches = parseEsslData(sn, rawData);
        if (!punches.isEmpty()) {
            batchInserter.batchInsert(punches);
            log.info("Ingested {} punches from device: {}", punches.size(), sn);
        }
        return punches.size();
    }

    /**
     * Parse ESSL CSV format data into PunchEntity list
     */
    private List<PunchEntity> parseEsslData(String sn, String rawData) {
        List<PunchEntity> punches = new ArrayList<>();
        try {
            String[] lines = rawData.split("\n");

            for (String line : lines) {
                line = line.trim();
                if (line.isEmpty()) continue;

                String[] fields = line.split(",");
                if (fields.length < 4) continue;

                String empCode = fields[0].trim();
                String timeStr = fields[1].trim();
                String inOutMode = fields[2].trim(); // "IN" or "OUT"
                String verifyMode = fields[3].trim();

                // ✅ FIXED: inoutStatus is a STRING, not enum
                // Normalize to uppercase
                String inoutStatus = normalizeInOutStatus(inOutMode);

                PunchEntity punch = PunchEntity.builder()
                        .deviceSn(sn)
                        .empCode(empCode)
                        .empId(empCode) // Use empCode as empId if not provided
                        .ts(Instant.parse(timeStr))
                        .inoutStatus(inoutStatus)  // ✅ String value
                        .verifyMode(verifyMode)
                        .status(PunchEntity.PunchStatus.PENDING)  // ✅ Use correct enum
                        .rawData(line)
                        .source("ESSL")
                        .build();

                punches.add(punch);
            }
        } catch (Exception e) {
            log.error("Error parsing ESSL data from device {}: {}", sn, e.getMessage());
        }
        return punches;
    }

    /**
     * Normalize IN/OUT status to uppercase
     * Handles: "in", "IN", "out", "OUT", "1", "0"
     */
    private String normalizeInOutStatus(String value) {
        if (value == null || value.isEmpty()) {
            return "IN"; // Default
        }

        String normalized = value.toUpperCase().trim();

        // Handle numeric codes
        if ("1".equals(normalized) || "0".equals(normalized)) {
            return "1".equals(normalized) ? "IN" : "OUT";
        }

        // Handle text values
        if (normalized.startsWith("IN")) {
            return "IN";
        } else if (normalized.startsWith("OUT")) {
            return "OUT";
        }

        return "IN"; // Default fallback
    }
}
