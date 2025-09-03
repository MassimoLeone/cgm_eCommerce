package de.cgm.ecommerce.service.impl;

import de.cgm.ecommerce.api.dto.OrderDetailsDto;
import de.cgm.ecommerce.api.dto.OrderSummaryDto;
import de.cgm.ecommerce.domain.Order;
import de.cgm.ecommerce.domain.OrderItem;
import de.cgm.ecommerce.repo.OrderRepository;
import de.cgm.ecommerce.service.OrderQueryService;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.UUID;

import static de.cgm.ecommerce.service.BusinessExceptions.NotFound;

@Service
public class OrderQueryServiceImpl implements OrderQueryService
{
    private final OrderRepository orders;

    public OrderQueryServiceImpl(OrderRepository orders)
    {
        this.orders = orders;
    }

    @Override
    @Transactional(readOnly = true)
    public OrderDetailsDto get(UUID id)
    {
        Order order = orders.findWithDetailsById(id).orElseThrow(() -> new NotFound(String.format("Order not found: %s", id)));

        return new OrderDetailsDto(order.getId(), order.getCustomer().getId(), order.getCustomer().getFullName(), order.getTotalAmount(),
                                   order.getCurrency(), order.getCreatedAt(), order.getItems().stream().map(this::toDto).toList());
    }

    @Override
    @Transactional(readOnly = true)
    public List<UUID> listIds()
    {
        return orders.findAllIdsOrderByCreatedDesc();
    }

    @Override
    @Transactional(readOnly = true)
    public List<OrderSummaryDto> summaries()
    {
        return orders.findSummariesOrderByCreatedDesc();
    }

    private OrderDetailsDto.OrderLineDto toDto(OrderItem item)
    {
        return new OrderDetailsDto.OrderLineDto(item.getProduct().getId(), item.getProduct().getSku(), item.getProduct().getName(),
                                                item.getQuantity(), item.getUnitPrice(), item.getCurrency());
    }

}