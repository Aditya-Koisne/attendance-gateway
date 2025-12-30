package com.example.gateway.model.dto;

import java.time.Instant;
import java.time.LocalDateTime;

public record PunchDto(
        Long id,
        String deviceSn,
        String empCode,
        LocalDateTime ts,
        String inoutStatus,
        String status,
        int retryCount,
        String lastError,
        String verifyMode,
        Instant createdAt,
        Instant sentAt,
        Instant nextAttemptAt
) {}
