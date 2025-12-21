package com.trafficguard.backend.model;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.Map;

public record TrafficLogEvent(
        String correlationId,
        String method,
        String uri,
        String clientIp,
        int status,
        long durationMs,
        Map<String, String> headers,
        String requestBody,
        String responseBody,
        LocalDateTime timestamp
) {
}
