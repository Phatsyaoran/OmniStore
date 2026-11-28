package com.omnistore.dto;

import java.math.BigDecimal;
import java.time.OffsetDateTime;
import java.util.List;
import java.util.Map;

public record OrderDto(
        Long id,
        String orderCode,
        String customerName,
        String customerPhone,
        String shippingAddress,
        String note,
        String status,
        BigDecimal totalAmount,
        String currency,
        List<OrderItemDto> items,
        OffsetDateTime createdAt,
        OffsetDateTime updatedAt
) {
    public record OrderItemDto(
            Long id,
            Long productId,
            String productName,
            String thumbnailUrl,
            BigDecimal unitPrice,
            Integer quantity,
            Map<String, String> selectedAttributes
    ) {}
}
