package de.cgm.ecommerce.api;

import de.cgm.ecommerce.api.dto.OrderDetailsDto;
import de.cgm.ecommerce.api.dto.OrderDtos.CreateOrderRequest;
import de.cgm.ecommerce.api.dto.OrderDtos.OrderResponse;
import de.cgm.ecommerce.api.dto.OrderSummaryDto;
import de.cgm.ecommerce.service.IdempotencyService;
import de.cgm.ecommerce.service.OrderQueryService;
import de.cgm.ecommerce.service.OrderService;
import jakarta.validation.Valid;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.UUID;

@RestController
@RequestMapping("/api/v1/orders")
public class OrderController {

    private final OrderService service;
    private final OrderQueryService queries;
    private final IdempotencyService idem;

    public OrderController(OrderService service, OrderQueryService queries, IdempotencyService idem) {
        this.service = service;
        this.queries = queries;
        this.idem = idem;
    }

    /**
     * I dont use filter to keep idempotency local to the order endpoint, because it is
     * simplest for the MVP and makes behavior explicit for reviewers.
     * In a larger system, I’d use a cross-cutting component
     * with route scoping and a normalizer for the request template.
     */
    @PostMapping
    public ResponseEntity<?> create(@Valid @RequestBody CreateOrderRequest req,
                                    @RequestHeader(value = "Idempotency-Key", required = false) String key) {
        if (Objects.isNull(key) || key.isBlank()) {
            var id = service.place(req);
            return ResponseEntity.status(201).body(new OrderResponse(id));
        }

        // idempotent path
        var reqHash = idem.hashBody(req);
        if (idem.collision(key, reqHash)) {
            return ResponseEntity.status(409).body(Map.of("error", "Idempotency-Key reused with a different request"));
        }
        var stored = idem.find(key);
        if (stored != null) {
            return ResponseEntity.status(stored.status()).body(stored.body());
        }

        var id = service.place(req);
        var body = new OrderResponse(id);
        idem.store(key, reqHash, 201, body);
        return ResponseEntity.status(201).body(body);
    }

    @GetMapping("/{id}")
    public OrderDetailsDto get(@PathVariable UUID id) {
        return queries.get(id);
    }

    @GetMapping
    public List<UUID> listIds() {
        return queries.listIds();
    }


    @GetMapping("/summary")
    public List<OrderSummaryDto> summary()
    {
        return queries.summaries();
    }


}
