package com.example.gateway.model.dto;

import java.time.Instant;

public record QueueHealthDto(
        Long pendingCount,
        Long processingCount,
        Long sentCount,
        Long deadCount,
        String status,          // HEALTHY, WARNING, CRITICAL
        Instant timestamp
) {}
