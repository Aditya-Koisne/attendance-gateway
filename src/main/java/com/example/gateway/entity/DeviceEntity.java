package com.example.gateway.entity;

import jakarta.persistence.*;
import lombok.*;
import org.hibernate.annotations.CreationTimestamp;
import org.hibernate.annotations.UpdateTimestamp;

import java.time.Instant;

@Entity
@Table(name = "devices")
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class DeviceEntity {

    @Id
    @Column(name = "device_sn", nullable = false, unique = true)
    private String deviceSn;

    @Column(name = "device_name", nullable = false)
    private String deviceName;

    @Column(name = "device_model")
    private String deviceModel;

    @Column(name = "device_type")
    private String deviceType;

    @Column(name = "manufacturer")
    private String manufacturer;

    @Column(name = "mac_address", unique = true)
    private String macAddress;

    @Column(name = "sentry_gateway_mac")
    private String sentryGatewayMac;

    // ✅ ADD CID FIELD
    @Column(name = "cid", nullable = false)
    private String cid;

    @Column(name = "location")
    private String location;

    @Column(name = "ip_address", length = 15)
    private String ipAddress;

    @Column(name = "port")
    private Integer port;

    @Column(name = "username")
    private String username;

    @Column(name = "password")
    private String password;

    @Column(name = "enabled", nullable = false)
    @Builder.Default
    private Boolean enabled = true;

    @Column(name = "last_sync")
    private Instant lastSync;

    @Column(name = "status", length = 50)
    private String status;

    @Column(name = "online")
    private Boolean online;

    @Column(name = "is_online")
    private Boolean isOnline;

    @CreationTimestamp
    @Column(name = "created_at", nullable = false, updatable = false)
    private Instant createdAt;

    @UpdateTimestamp
    @Column(name = "updated_at", nullable = false)
    private Instant updatedAt;
}
