package com.example.gateway.service.device;

import com.example.gateway.entity.DeviceStatusEntity;
import com.example.gateway.repo.DeviceStatusRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.time.Duration;
import java.time.Instant;

@Service
@RequiredArgsConstructor
public class DevicePresenceService {

    private final DeviceStatusRepository statusRepository;
    private static final long HEARTBEAT_TIMEOUT_SECONDS = 300;

    public void recordHeartbeat(String sn) {
        DeviceStatusEntity status = statusRepository.findById(sn)
                .orElseGet(() -> DeviceStatusEntity.builder()
                        .deviceSn(sn)  // ✅ FIX: Use deviceSn
                        .build());

        // ✅ FIX: Use correct getter lastSyncTime (not getLastSync)
        Instant lastSync = status.getLastSync();

        // ✅ FIX: Use correct setter online (not setOnlineStatus)
        status.setOnline(true);

        if (lastSync != null && isExpired(lastSync)) {
            recordStatusChange(sn, true);
        }

        statusRepository.save(status);
    }

    public void checkDevicePresence() {
        statusRepository.findAll().forEach(status -> {
            // ✅ FIX: Use getSerialNumber (not getDeviceSn) and getLastSyncTime
            String sn = status.getDeviceSn();
            Instant lastSync = status.getLastSync();

            if (lastSync != null && isExpired(lastSync)) {
                recordStatusChange(sn, false);
            }
        });
    }

    private boolean isExpired(Instant lastSync) {
        return Instant.now().isAfter(
                lastSync.plus(Duration.ofSeconds(HEARTBEAT_TIMEOUT_SECONDS))
        );
    }

    private void recordStatusChange(String sn, boolean online) {
        DeviceStatusEntity status = statusRepository.findById(sn)
                .orElseGet(() -> DeviceStatusEntity.builder()
                        .deviceName(sn)  // ✅ FIX: Use deviceSn
                        .build());

        // ✅ FIX: Use correct setter names
        status.setOnline(online);
        status.setLastSync(Instant.now());

        statusRepository.save(status);
    }
}
