package com.example.gateway.service.ingest;

import com.example.gateway.entity.DeviceEntity;
import com.example.gateway.repo.DeviceRepository;
import com.example.gateway.repo.PunchBatchInserter;
import com.example.gateway.repo.PunchRepository;
import com.fasterxml.jackson.databind.JsonNode;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.time.format.DateTimeParseException;
import java.util.*;

@Slf4j
@Service
@RequiredArgsConstructor
public class HikvisionIngestService {

    private static final DateTimeFormatter HIKVISION_TS =
            DateTimeFormatter.ofPattern("yyyy-MM-dd'T'HH:mm:ss'Z'");

    private final DeviceRepository deviceRepo;
    private final PunchRepository punchRepo;
    private final PunchBatchInserter batchInserter;

    @Transactional
    public int ingestHikvisionEvents(String deviceSn, JsonNode eventsNode) {
        if (eventsNode == null || eventsNode.isMissingNode()) return 0;

        // ✅ FIXED: Changed from DeviceEntity::isEnabled to lambda
        Optional<DeviceEntity> deviceOpt = deviceRepo.findById(deviceSn);
        if (deviceOpt.isEmpty() || !deviceOpt.get().getEnabled()) {
            log.warn("Device not found or disabled: {}", deviceSn);
            return 0;
        }

        List<PunchBatchInserter.PunchInsertRow> rows = new ArrayList<>();
        Map<LocalDateTime, Parsed> byTime = new LinkedHashMap<>();

        JsonNode acsEventList = eventsNode.path("AcsEventList").path("AcsEvent");
        if (acsEventList.isMissingNode() || !acsEventList.isArray()) {
            log.warn("No AcsEvent array in response for {}", deviceSn);
            return 0;
        }

        for (JsonNode event : acsEventList) {
            Parsed p = parseHikvisionEvent(event);
            if (p != null) {
                byTime.put(p.ts, p);
            }
        }

        if (byTime.isEmpty()) return 0;

        log.info("Processing {} Hikvision events for device {}", byTime.size(), deviceSn);
        List<Parsed> orderedPunches = new ArrayList<>(byTime.values());

        if (!orderedPunches.isEmpty()) {
            LocalDateTime firstTs = orderedPunches.get(0).ts;
            String emp = orderedPunches.get(0).emp;

            Optional<String> lastStatusOpt = punchRepo.lastInOutForDay(
                    deviceSn, emp, firstTs.toLocalDate()
            );
            String current = lastStatusOpt.orElse(null);

            for (Parsed p : orderedPunches) {
                // Determine IN/OUT status
                String inOutStatus = p.hikvisionMinor == 1 ? "IN"
                        : p.hikvisionMinor == 2 ? "OUT"
                        : (current == null || "OUT".equals(current)) ? "IN" : "OUT";
                current = inOutStatus;

                rows.add(new PunchBatchInserter.PunchInsertRow(
                        deviceSn,
                        p.emp,
                        p.ts,
                        "PENDING",
                        p.verifyMode,
                        p.raw,
                        p.raw,
                        inOutStatus
                ));

                log.debug("Hikvision punch: emp={} ts={} verify={} inOut={}",
                        p.emp, p.ts, p.verifyMode, inOutStatus);
            }
        }

        int inserted = batchInserter.batchInsertIgnore(rows);
        log.info("Inserted {} Hikvision punches for device {}", inserted, deviceSn);
        return inserted;
    }

    private Parsed parseHikvisionEvent(JsonNode event) {
        try {
            String empCode = event.path("employeeNo").asText(null);
            if (empCode == null || empCode.isBlank()) {
                log.debug("Event missing employeeNo");
                return null;
            }

            String absTime = event.path("absoluteTime").asText(null);
            String eventName = event.path("eventName").asText("Unknown");
            String verifyMode = event.path("verifyMode").asText("unknown");
            int minor = event.path("minor").asInt(0);

            LocalDateTime ts = parseTimestamp(absTime);
            if (ts == null) {
                log.warn("Could not parse timestamp: {}", absTime);
                return null;
            }

            return new Parsed(empCode, ts, eventName, verifyMode, minor, event.toString());
        } catch (Exception e) {
            log.warn("Failed to parse Hikvision event", e);
            return null;
        }
    }

    private LocalDateTime parseTimestamp(String absTime) {
        if (absTime == null || absTime.isBlank()) return null;
        try {
            return LocalDateTime.parse(absTime, HIKVISION_TS);
        } catch (DateTimeParseException e1) {
            try {
                DateTimeFormatter alt = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss");
                return LocalDateTime.parse(absTime.replace("T", " ").replace("Z", ""), alt);
            } catch (Exception e2) {
                log.warn("Failed to parse timestamp: {}", absTime);
                return null;
            }
        }
    }

    private record Parsed(
            String emp,
            LocalDateTime ts,
            String status,
            String verifyMode,
            int hikvisionMinor,
            String raw
    ) {}
}
