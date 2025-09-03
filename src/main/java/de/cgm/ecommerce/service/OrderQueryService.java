package de.cgm.ecommerce.service;

import de.cgm.ecommerce.api.dto.OrderDetailsDto;
import de.cgm.ecommerce.api.dto.OrderSummaryDto;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.UUID;

public interface OrderQueryService {
    OrderDetailsDto get(UUID id);
    List<UUID> listIds();

    @Transactional(readOnly = true)
    List<OrderSummaryDto> summaries();
}
