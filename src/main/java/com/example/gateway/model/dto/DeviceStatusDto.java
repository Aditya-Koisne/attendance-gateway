package com.example.gateway.model.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.Instant;

/**
 * DeviceStatusDto - DTO for device status
 *
 * SCHEMA ALIGNMENT:
 * ✅ All fields match DeviceStatusEntity
 * ✅ Used for API responses
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class DeviceStatusDto {

    // ✅ CORRECTED: Field name matches entity
    private String deviceSn;

    private String deviceName;
    private String status;
    private Boolean online;
    private String onlineStatus;
    private Instant lastHeartbeat;

    // ✅ CORRECTED: Field name is 'lastSync' not 'lastSyncTime'
    private Instant lastSync;

    private Integer syncCount;
    private Integer errorCount;

    // ✅ CORRECTED: Field name is 'lastError' not 'errorMessage'
    private String lastError;

    private Double cpuUsage;
    private Double memoryUsage;
    private Double diskUsage;
    private String networkStatus;
    private Integer punchCount;
    private Integer pendingPunches;
    private Instant createdAt;
    private Instant updatedAt;

    // Computed field
    private Double successRate;
}
