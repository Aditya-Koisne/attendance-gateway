package com.example.gateway.service.monitoring;

import com.example.gateway.config.properties.AppProperties;
import com.example.gateway.repo.PunchRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Instant;
import java.time.temporal.ChronoUnit;

@Slf4j
@Service
@RequiredArgsConstructor
public class RetentionCleanupService {

    private final PunchRepository punchRepository;
    private final AppProperties appProperties;

    /**
     * Run cleanup based on retention settings (default: every hour)
     */
    @Scheduled(fixedRateString = "${app.retention.intervalMinutes:60}", timeUnit = java.util.concurrent.TimeUnit.MINUTES)
    @Transactional
    public void cleanupOldRecords() {
        if (!appProperties.getRetention().isEnabled()) {
            log.debug("Retention cleanup disabled");
            return;
        }

        try {
            Instant now = Instant.now();

            // Clean sent records older than configured days
            Instant sentCutoff = now.minus(appProperties.getRetention().getSentDays(), ChronoUnit.DAYS);
            log.info("Cleaning sent records older than {} days (before {})",
                    appProperties.getRetention().getSentDays(), sentCutoff);

            // Clean dead records older than configured days
            Instant deadCutoff = now.minus(appProperties.getRetention().getDeadDays(), ChronoUnit.DAYS);
            log.info("Cleaning dead records older than {} days (before {})",
                    appProperties.getRetention().getDeadDays(), deadCutoff);

            // Clean pending records older than configured days
            Instant pendingCutoff = now.minus(appProperties.getRetention().getPendingDays(), ChronoUnit.DAYS);
            log.info("Cleaning pending records older than {} days (before {})",
                    appProperties.getRetention().getPendingDays(), pendingCutoff);

            // Note: Implement actual deletion in repository
            // This is a placeholder for retention logic

            log.info("Retention cleanup completed");
        } catch (Exception e) {
            log.error("Error running retention cleanup", e);
        }
    }
}
