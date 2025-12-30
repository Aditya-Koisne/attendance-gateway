package com.example.gateway.entity;

import jakarta.persistence.*;
import lombok.*;
import org.hibernate.annotations.CreationTimestamp;
import org.hibernate.annotations.UpdateTimestamp;

import java.time.Instant;

/**
 * DeviceStatusEntity - Real-time device health and metrics
 * Maps to: device_status table
 */
@Entity
@Table(name = "device_status", indexes = {
        @Index(name = "idx_device_status_device_sn", columnList = "device_sn"),
        @Index(name = "idx_device_status_online", columnList = "online"),
        @Index(name = "idx_device_status_last_sync", columnList = "last_sync")
})
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class DeviceStatusEntity {

    @Id
    @Column(name = "device_sn", nullable = false, unique = true, length = 255)
    private String deviceSn;

    @Column(name = "device_name", length = 255)
    private String deviceName;

    @Column(name = "status", nullable = false, length = 50)
    @Builder.Default
    private String status = "OFFLINE";

    @Column(name = "online")
    @Builder.Default
    private Boolean online = false;

    @Column(name = "online_status", length = 50)
    @Builder.Default
    private String onlineStatus = "OFFLINE";

    @Column(name = "last_heartbeat")
    private Instant lastHeartbeat;

    @Column(name = "last_sync")
    private Instant lastSync;

    @Column(name = "sync_count")
    @Builder.Default
    private Integer syncCount = 0;

    @Column(name = "error_count")
    @Builder.Default
    private Integer errorCount = 0;

    @Column(name = "last_error", columnDefinition = "TEXT")
    private String lastError;

    // ✅ FIXED: Removed precision and scale - PostgreSQL DOUBLE PRECISION doesn't support them
    @Column(name = "cpu_usage")
    private Double cpuUsage;

    @Column(name = "memory_usage")
    private Double memoryUsage;

    @Column(name = "disk_usage")
    private Double diskUsage;

    @Column(name = "network_status", length = 50)
    private String networkStatus;

    @Column(name = "punch_count")
    @Builder.Default
    private Integer punchCount = 0;

    @Column(name = "pending_punches")
    @Builder.Default
    private Integer pendingPunches = 0;

    @CreationTimestamp
    @Column(name = "created_at", nullable = false, updatable = false)
    private Instant createdAt;

    @UpdateTimestamp
    @Column(name = "updated_at", nullable = false)
    private Instant updatedAt;

    /**
     * Calculate success rate
     */
    public double calculateSuccessRate() {
        if (punchCount == null || punchCount == 0) {
            return 0.0;
        }
        int failedCount = errorCount != null ? errorCount : 0;
        int successCount = punchCount - failedCount;
        return (successCount * 100.0) / punchCount;
    }

    /**
     * Check if device is healthy
     */
    public boolean isHealthy() {
        if (!Boolean.TRUE.equals(online)) {
            return false;
        }
        if (lastSync == null) {
            return false;
        }
        return lastSync.isAfter(Instant.now().minusSeconds(300));
    }
}
