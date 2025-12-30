package com.example.gateway.entity;

import jakarta.persistence.*;
import lombok.*;
import java.time.Instant;

/**
 * PunchEntity - Stores attendance punch records
 */
@Entity
@Table(name = "punches", indexes = {
        @Index(name = "idx_punch_status", columnList = "status"),
        @Index(name = "idx_punch_device", columnList = "device_sn"),
        @Index(name = "idx_punch_emp", columnList = "emp_id")
})
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class PunchEntity {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    // Device identification
    @Column(name = "device_sn", nullable = false)
    private String deviceSn;

    @Column(name = "device_name")
    private String deviceName;

    @Column(name = "device_mac_address", nullable = false)
    private String deviceMacAddress;

    @Column(name = "sentry_gateway_mac", nullable = false)
    private String sentryGatewayMacAddress;

    @Column(nullable = false)
    private String cid;

    // Employee identification
    @Column(name = "emp_code")
    private String empCode;

    @Column(name = "emp_id", nullable = false)
    private String empId;

    // Punch details
    @Column(nullable = false)
    private Instant ts;

    @Column(name = "real_date")
    private String realDate;

    @Column(name = "real_time")
    private String realTime;

    @Column(name = "verify_mode")
    private String verifyMode;

    @Column(name = "inout_status", nullable = false)
    private String inoutStatus; // "IN" or "OUT"

    // Processing status
    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    @Builder.Default
    private PunchStatus status = PunchStatus.PENDING;

    @Builder.Default
    @Column(name = "retry_count", nullable = false)
    private int retryCount = 0;

    @Column(name = "error_message")
    private String errorMessage;

    @Column(name = "next_retry_at")
    private Instant nextRetryAt;

    // ✅ ADD THESE FIELDS
    @Column(name = "sent_at")
    private Instant sentAt;

    @Column(name = "last_error")
    private String lastError;

    @Column(name = "next_attempt_at")
    private Instant nextAttemptAt;

    // Metadata
    @Column(name = "source")
    private String source;

    @Column(name = "raw_data", columnDefinition = "TEXT")
    private String rawData;

    @Builder.Default
    @Column(name = "created_at", nullable = false, updatable = false)
    private Instant createdAt = Instant.now();

    @Builder.Default
    @Column(name = "updated_at", nullable = false)
    private Instant updatedAt = Instant.now();

    @PreUpdate
    public void preUpdate() {
        this.updatedAt = Instant.now();
    }

    public enum PunchStatus {
        PENDING,
        PROCESSING,
        SENT,
        DEAD
    }
}
