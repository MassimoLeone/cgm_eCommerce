package de.cgm.ecommerce.service.impl;

import de.cgm.ecommerce.api.dto.OrderDtos.CreateOrderItem;
import de.cgm.ecommerce.api.dto.OrderDtos.CreateOrderRequest;
import de.cgm.ecommerce.domain.Customer;
import de.cgm.ecommerce.domain.Order;
import de.cgm.ecommerce.domain.OrderItem;
import de.cgm.ecommerce.domain.Product;
import de.cgm.ecommerce.repo.CustomerRepository;
import de.cgm.ecommerce.repo.OrderItemRepository;
import de.cgm.ecommerce.repo.OrderRepository;
import de.cgm.ecommerce.repo.ProductRepository;
import de.cgm.ecommerce.service.OrderService;
import jakarta.transaction.Transactional;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.dao.OptimisticLockingFailureException;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.util.*;

import static de.cgm.ecommerce.service.BusinessExceptions.*;

@Service
public class OrderServiceImpl implements OrderService {
    private static final Logger LOG = LoggerFactory.getLogger(OrderServiceImpl.class);

    private final OrderRepository orders;
    private final OrderItemRepository orderItems;
    private final ProductRepository products;
    private final CustomerRepository customers;

    public OrderServiceImpl(OrderRepository orders, OrderItemRepository orderItems, ProductRepository products, CustomerRepository customers) {
        this.orders = orders;
        this.orderItems = orderItems;
        this.products = products;
        this.customers = customers;
    }

    @Override
    @Transactional
    public UUID place(CreateOrderRequest req) {
        final Customer customer = customers.findById(req.customerId())
                                     .orElseThrow(() -> new NotFound("Customer not found"));

        LOG.info("Placing order for customer={} with {} items", req.customerId(), req.items().size());

        // Load products into map
        Map<UUID, Product> productMap = new HashMap<>();
        for (CreateOrderItem item : req.items()) {
            Product p = products.findById(item.productId())
                                .orElseThrow(() -> new NotFound("Product not found: " + item.productId()));
            if (!p.isActive()) throw new NotFound("Product inactive: " + p.getId());
            productMap.put(p.getId(), p);
        }

        // Validate stock
        for (CreateOrderItem item : req.items()) {
            Product p = productMap.get(item.productId());
            if (p.getStock() < item.quantity()) {
                throw new InsufficientStock("Insufficient stock for product " + p.getId());
            }
        }

        // Deduct stock with optimistic locking retry
        int retries = 3;
        while (true) {
            try {
                for (CreateOrderItem item : req.items()) {
                    Product p = productMap.get(item.productId());
                    p.setStock(p.getStock() - item.quantity());
                    products.save(p); // @Version will increment
                }
                break;
            } catch (OptimisticLockingFailureException e) {
                retries -= 1;
                LOG.warn("Optimistic lock on stock update, retries left={}", retries);
                if (retries == 0) throw e;
                // reload products
                for (UUID id : productMap.keySet()) {
                    productMap.put(id, products.findById(id).orElseThrow());
                }
            }
        }

        final Order order = new Order();
        order.setCustomer(customer);
        order.setCurrency("EUR");

        BigDecimal total = BigDecimal.ZERO;
        for (CreateOrderItem item : req.items()) {
            Product p = productMap.get(item.productId());
            OrderItem oi = new OrderItem();
            oi.setOrder(order);
            oi.setProduct(p);
            oi.setQuantity(item.quantity());
            oi.setUnitPrice(p.getPrice());
            oi.setCurrency(p.getCurrency());
            order.getItems().add(oi);
            total = total.add(p.getPrice().multiply(BigDecimal.valueOf(item.quantity())));
        }
        order.setTotalAmount(total);

        orders.save(order);

        LOG.info("Order successfuly placed id={}", order.getId());
        return order.getId();
    }
}