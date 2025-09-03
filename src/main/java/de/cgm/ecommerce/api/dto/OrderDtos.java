package de.cgm.ecommerce.api.dto;

import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotNull;

import java.util.List;
import java.util.UUID;

public class OrderDtos
{
    public record CreateOrderItem(@NotNull UUID productId, @Min(1) int quantity) { }

    public record CreateOrderRequest(@NotNull UUID customerId, @NotNull List<CreateOrderItem> items) { }

    public record OrderResponse(UUID id) { }
}