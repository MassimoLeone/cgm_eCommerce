package de.cgm.ecommerce.api.dto;

import jakarta.validation.constraints.*;
import java.math.BigDecimal;
import java.util.UUID;

public record ProductDto(
        UUID id,
        @NotBlank String sku,
        @NotBlank String name,
        @Positive BigDecimal price,
        @NotBlank String currency,
        @Min(0) int stock,
        boolean active
) {}