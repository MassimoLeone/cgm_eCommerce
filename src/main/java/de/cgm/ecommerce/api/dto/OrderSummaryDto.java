package de.cgm.ecommerce.api.dto;

import java.math.BigDecimal;
import java.time.Instant;
import java.util.UUID;

public record OrderSummaryDto(
        UUID id,
        String customerName,
        BigDecimal totalAmount,
        String currency,
        Instant createdAt
) {}
