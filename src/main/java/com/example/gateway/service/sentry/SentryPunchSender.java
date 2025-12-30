package com.example.gateway.service.sentry;

import com.example.gateway.entity.PunchEntity;
import com.example.gateway.repo.PunchRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import java.time.Duration;
import java.time.Instant;
import java.util.List;
import java.util.concurrent.CompletableFuture;

/**
 * SenderService - Processes and sends pending punches to Sentry API
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class SentryPunchSender {

    private final PunchRepository punchRepo;
    private final SentryApiClient sentryApiClient;

    /**
     * Process pending punches (called by scheduler)
     */
    public void processPendingPunches() {
        try {
            int limit = 100;

            // ✅ FIXED: Use PunchEntity.PunchStatus.PENDING
            List<PunchEntity> pending = punchRepo.findPendingForRetry(
                    PunchEntity.PunchStatus.PENDING.name(),
                    limit
            );

            log.info("Processing {} pending punches", pending.size());

            for (PunchEntity punch : pending) {
                processPunch(punch);
            }

            log.info("Finished processing {} punches", pending.size());

        } catch (Exception e) {
            log.error("Error processing pending punches", e);
        }
    }

    /**
     * Process single punch
     */
    private void processPunch(PunchEntity punch) {
        try {
            // ✅ FIXED: Use PunchEntity.PunchStatus.PROCESSING
            punch.setStatus(PunchEntity.PunchStatus.PROCESSING);
            punchRepo.save(punch);

            // Send to Sentry
            boolean sent = sendToSentry(punch);

            if (sent) {
                // ✅ FIXED: Use PunchEntity.PunchStatus.SENT
                punch.setStatus(PunchEntity.PunchStatus.SENT);
                punch.setSentAt(Instant.now());  // ✅ Now exists
                punch.setErrorMessage(null); // Clear any previous error
                log.info("✓ Successfully sent punch ID: {} for employee: {}",
                        punch.getId(), punch.getEmpId());
            } else {
                handleRetry(punch);
            }

            punchRepo.save(punch);

        } catch (Exception e) {
            log.error("Error processing punch ID: {}", punch.getId(), e);
            handleRetry(punch);
        }
    }

    /**
     * Send punch to Sentry API
     */
    private boolean sendToSentry(PunchEntity punch) {
        try {
            return sentryApiClient.sendPunch(punch);
        } catch (Exception e) {
            log.error("Failed to send punch to Sentry: {}", e.getMessage());
            return false;
        }
    }

    /**
     * Handle retry logic with exponential backoff
     */
    private void handleRetry(PunchEntity punch) {
        int retryCount = punch.getRetryCount();

        if (retryCount >= 5) {
            // Max retries exceeded - mark as DEAD
            // ✅ FIXED: Use PunchEntity.PunchStatus.DEAD
            punch.setStatus(PunchEntity.PunchStatus.DEAD);
            punch.setLastError("Max retries exceeded");  // ✅ Now exists
            log.warn("✗ Punch ID {} marked as DEAD after {} retries",
                    punch.getId(), retryCount);
        } else {
            // Schedule next retry with exponential backoff
            punch.setRetryCount(retryCount + 1);

            // Exponential backoff: 5s, 10s, 20s, 40s, 80s (max 5 min)
            long backoffMs = Math.min(5000L * (long) Math.pow(2, retryCount), 300000L);

            punch.setNextAttemptAt(Instant.now().plus(Duration.ofMillis(backoffMs)));  // ✅ Now exists

            // ✅ FIXED: Use PunchEntity.PunchStatus.PENDING
            punch.setStatus(PunchEntity.PunchStatus.PENDING);

            log.info("Scheduled retry #{} for punch ID {} in {}ms",
                    retryCount + 1, punch.getId(), backoffMs);
        }
    }

    /**
     * Process punches asynchronously
     */
    public void processAsyncBatch() {
        CompletableFuture.runAsync(this::processPendingPunches)
                .exceptionally(ex -> {
                    log.error("Async batch processing failed", ex);
                    return null;
                });
    }
}
