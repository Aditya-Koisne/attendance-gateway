package com.example.gateway.model.request;

import jakarta.validation.constraints.NotBlank;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class DeviceCreateRequest {

    @NotBlank(message = "Device serial number is required")
    private String deviceSn;

    @NotBlank(message = "Device name is required")
    private String deviceName;

    private String deviceModel;
    private String deviceType;
    private String manufacturer;
    private String macAddress;
    private String sentryGatewayMac;

    // ✅ ADD CID FIELD (REQUIRED)
    @NotBlank(message = "CID is required")
    private String cid;

    private String location;
    private String ipAddress;
    private Integer port;
    private Boolean enabled;
}
