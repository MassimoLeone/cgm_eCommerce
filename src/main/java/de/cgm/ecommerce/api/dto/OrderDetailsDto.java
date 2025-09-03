package de.cgm.ecommerce.api.dto;

import java.math.BigDecimal;
import java.time.Instant;
import java.util.List;
import java.util.UUID;

public record OrderDetailsDto(
        UUID id,
        UUID customerId,
        String customerName,
        BigDecimal totalAmount,
        String currency,
        Instant createdAt,
        List<OrderLineDto> items
) {
    public record OrderLineDto(
            UUID productId,
            String sku,
            String name,
            int quantity,
            BigDecimal unitPrice,
            String currency
    ) {}
}
