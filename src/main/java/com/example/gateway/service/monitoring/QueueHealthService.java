package com.example.gateway.service.monitoring;

import com.example.gateway.entity.PunchEntity;
import com.example.gateway.repo.PunchRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Service;

/**
 * QueueHealthService - Monitor and report queue health status
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class QueueHealthService {

    private final PunchRepository punchRepository;

    /**
     * Get current queue health status
     */
    public QueueHealth getQueueHealth() {
        try {
            // ✅ FIXED: Use PunchEntity.PunchStatus enum
            long pendingCount = punchRepository.countByStatus(PunchEntity.PunchStatus.PENDING);
            long processingCount = punchRepository.countByStatus(PunchEntity.PunchStatus.PROCESSING);
            long sentCount = punchRepository.countByStatus(PunchEntity.PunchStatus.SENT);
            long deadCount = punchRepository.countByStatus(PunchEntity.PunchStatus.DEAD);

            return QueueHealth.builder()
                    .pendingCount(pendingCount)
                    .processingCount(processingCount)
                    .sentCount(sentCount)
                    .deadCount(deadCount)
                    .healthy(pendingCount < 1000 && deadCount < 100)
                    .build();
        } catch (Exception e) {
            log.error("Error getting queue health", e);
            return QueueHealth.builder()
                    .pendingCount(0)
                    .processingCount(0)
                    .sentCount(0)
                    .deadCount(0)
                    .healthy(false)
                    .build();
        }
    }

    /**
     * Monitor queue health periodically (every 60 seconds)
     */
    @Scheduled(fixedRate = 60000)
    public void monitorQueueHealth() {
        try {
            QueueHealth health = getQueueHealth();

            log.info("Queue Health - Pending: {}, Processing: {}, Sent: {}, Dead: {}, Healthy: {}",
                    health.getPendingCount(),
                    health.getProcessingCount(),
                    health.getSentCount(),
                    health.getDeadCount(),
                    health.isHealthy());

            // Alert if queue is unhealthy
            if (!health.isHealthy()) {
                log.warn("⚠️ Queue health is degraded - Pending: {}, Dead: {}",
                        health.getPendingCount(),
                        health.getDeadCount());
            }
        } catch (Exception e) {
            log.error("Error monitoring queue health", e);
        }
    }

    /**
     * Queue health status DTO
     */
    @lombok.Data
    @lombok.Builder
    public static class QueueHealth {
        private long pendingCount;
        private long processingCount;
        private long sentCount;
        private long deadCount;
        private boolean healthy;
    }
}
