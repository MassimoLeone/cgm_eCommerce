package de.cgm.ecommerce.service;

import de.cgm.ecommerce.api.dto.OrderDtos.CreateOrderRequest;
import java.util.UUID;

public interface OrderService {
    UUID place(CreateOrderRequest req);
}