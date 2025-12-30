package com.example.gateway.model.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.Instant;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class DeviceDto {

    private String deviceSn;
    private String deviceName;
    private String deviceModel;
    private String deviceType;
    private String manufacturer;
    private String macAddress;
    private String sentryGatewayMac;

    // ✅ ADD CID FIELD
    private String cid;

    private String location;
    private String ipAddress;
    private Integer port;
    private String username;
    private Boolean enabled;
    private Instant lastSync;
    private String status;
    private Boolean online;
    private Boolean isOnline;
    private Instant createdAt;
    private Instant updatedAt;
}
