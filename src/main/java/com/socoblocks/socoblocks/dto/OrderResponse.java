package com.socoblocks.socoblocks.dto;

import java.math.BigDecimal;
import java.time.Instant;
import java.util.List;

public record OrderResponse(
        Long id,
        String buyer,
        String status,
        Instant createdAt,
        List<OrderItemResponse> items,
        int totalItems,
        BigDecimal total
) {
}