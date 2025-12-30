package com.example.gateway.service.monitoring;

import com.example.gateway.entity.PunchEntity;
import com.example.gateway.model.response.MetricsResponse;
import com.example.gateway.repo.DeviceRepository;
import com.example.gateway.repo.PunchRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.List;

/**
 * MetricsService - Provide system metrics and statistics
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class MetricsService {

    private final DeviceRepository deviceRepo;
    private final PunchRepository punchRepo;

    /**
     * Get comprehensive system metrics
     */
    public MetricsResponse getMetrics() {
        try {
            // Device metrics
            long totalDevices = deviceRepo.count();
            long enabledDevices = deviceRepo.countByEnabled(true);
            long disabledDevices = totalDevices - enabledDevices;

            // ✅ FIXED: Use PunchEntity.PunchStatus enum
            long totalPunches = punchRepo.count();
            long pendingPunches = punchRepo.countByStatus(PunchEntity.PunchStatus.PENDING);
            long sentPunches = punchRepo.countByStatus(PunchEntity.PunchStatus.SENT);
            long deadLetterPunches = punchRepo.countByStatus(PunchEntity.PunchStatus.DEAD);

            // Calculate success rate
            double successRate = totalPunches > 0 ? (double) sentPunches / totalPunches * 100 : 0;

            return MetricsResponse.builder()
                    .totalDevices(totalDevices)
                    .enabledDevices(enabledDevices)
                    .disabledDevices(disabledDevices)
                    .totalPunches(totalPunches)
                    .pendingPunches(pendingPunches)
                    .sentPunches(sentPunches)
                    .deadLetterPunches(deadLetterPunches)
                    .successRate(String.format("%.2f%%", successRate))
                    .timestamp(System.currentTimeMillis())
                    .build();
        } catch (Exception e) {
            log.error("Error calculating metrics", e);
            return MetricsResponse.builder()
                    .totalDevices(0L)
                    .enabledDevices(0L)
                    .disabledDevices(0L)
                    .totalPunches(0L)
                    .pendingPunches(0L)
                    .sentPunches(0L)
                    .deadLetterPunches(0L)
                    .successRate("0.00%")
                    .timestamp(System.currentTimeMillis())
                    .build();
        }
    }

    /**
     * Get recent error messages
     */
    public List<String> getRecentErrors() {
        try {
            return punchRepo.findRecentErrors(10);
        } catch (Exception e) {
            log.error("Error fetching recent errors", e);
            return new ArrayList<>();
        }
    }
}
