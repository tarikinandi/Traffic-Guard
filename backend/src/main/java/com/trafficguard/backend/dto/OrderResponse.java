package com.trafficguard.backend.dto;

import java.math.BigDecimal;
import java.time.LocalDateTime;

public record OrderResponse(
        String id,
        String customerName,
        String product,
        String status,
        BigDecimal totalPrice,
        LocalDateTime createdAt

) {
}
