package com.example.gateway.model.response;

import lombok.AllArgsConstructor;
import lombok.Builder;          // ✅ ADD THIS
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder                        // ✅ ADD THIS
public class MetricsResponse {
    private long totalDevices;
    private long enabledDevices;
    private long disabledDevices;
    private long totalPunches;
    private long pendingPunches;
    private long sentPunches;
    private long deadLetterPunches;
    private String successRate;
    private long timestamp;
}
