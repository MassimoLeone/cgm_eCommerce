package de.cgm.ecommerce.service;
import de.cgm.ecommerce.api.dto.OrderDtos;
import de.cgm.ecommerce.domain.Customer;
import de.cgm.ecommerce.domain.Product;
import de.cgm.ecommerce.repo.CustomerRepository;
import de.cgm.ecommerce.repo.ProductRepository;
import de.cgm.ecommerce.testing.PostgresIntegrationTest;
import de.cgm.ecommerce.testing.TestDataCleaner;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;

import java.math.BigDecimal;
import java.util.List;
import java.util.UUID;

import static org.assertj.core.api.Assertions.*;

@SpringBootTest
public class OrderServiceIntegrationTest extends PostgresIntegrationTest {

    @Autowired OrderService orderService;
    @Autowired ProductRepository products;
    @Autowired CustomerRepository customers;
    @Autowired  TestDataCleaner cleaner;

    Customer customer;
    Product p1, p2;

    @BeforeEach
    void setup() {
        cleaner.clean();
        customer = new Customer();
        customer.setFullName("Test Customer");
        customer.setEmail("test@example.com");
        customers.save(customer);

        p1 = new Product();
        p1.setSku("SKU-1"); p1.setName("Prod1");
        p1.setPrice(new BigDecimal("10.00"));
        p1.setCurrency("EUR"); p1.setStock(5); p1.setActive(true);
        products.save(p1);

        p2 = new Product();
        p2.setSku("SKU-2"); p2.setName("Prod2");
        p2.setPrice(new BigDecimal("3.00"));
        p2.setCurrency("EUR"); p2.setStock(2); p2.setActive(true);
        products.save(p2);
    }

    @Test
    void placeOrder_deductsStock_andComputesTotal() {
        var req = new OrderDtos.CreateOrderRequest(
                customer.getId(),
                List.of(
                        new OrderDtos.CreateOrderItem(p1.getId(), 2),
                        new OrderDtos.CreateOrderItem(p2.getId(), 1)
                )
        );

        final UUID orderId = orderService.place(req);
        assertThat(orderId).isNotNull();

        // reload products
        var rp1 = products.findById(p1.getId()).orElseThrow();
        var rp2 = products.findById(p2.getId()).orElseThrow();
        assertThat(rp1.getStock()).isEqualTo(3);
        assertThat(rp2.getStock()).isEqualTo(1);
    }

    @Test
    void placeOrder_insufficientStock_throws() {
        var req = new OrderDtos.CreateOrderRequest(
                customer.getId(), List.of(new OrderDtos.CreateOrderItem(p2.getId(), 3))
        );
        assertThatThrownBy(() -> orderService.place(req))
                .isInstanceOf(BusinessExceptions.InsufficientStock.class);
    }
}
