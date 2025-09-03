package de.cgm.ecommerce.service;

import de.cgm.ecommerce.domain.*;
import de.cgm.ecommerce.repo.*;
import de.cgm.ecommerce.testing.PostgresIntegrationTest;
import de.cgm.ecommerce.testing.TestDataCleaner;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;

import java.math.BigDecimal;
import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;

@SpringBootTest
class FbtServiceIntegrationTest extends PostgresIntegrationTest {

    @Autowired TestDataCleaner cleaner;
    @Autowired ProductRepository products;
    @Autowired CustomerRepository customers;
    @Autowired OrderRepository orders;
    @Autowired FbtService fbtService; // interface or impl

    Product a, b, c;
    Customer cust;

    @BeforeEach
    void seed() {
        cleaner.clean();

        a = prod("A", "A", "10.00", 100);
        b = prod("B", "B", "10.00", 100);
        c = prod("C", "C", "10.00", 100);
        products.saveAll(List.of(a, b, c));

        cust = new Customer(); cust.setFullName("C"); cust.setEmail("c@x"); customers.save(cust);

        // Orders:
        // (a,b), (a,b), (a,c)
        saveOrder(cust, List.of(item(a,1), item(b,1)));
        saveOrder(cust, List.of(item(a,1), item(b,1)));
        saveOrder(cust, List.of(item(a,1), item(c,1)));
    }

    @Test
    void fbt_topN_for_A_returns_B_then_C() {
        var list = fbtService.frequentlyBoughtTogether(a.getId(), 3);
        assertThat(list).hasSizeGreaterThanOrEqualTo(2);
        assertThat(list.get(0).sku()).isEqualTo("B");
        assertThat(list.get(1).sku()).isEqualTo("C");
    }

    // --- helpers
    //
    private Product prod(String sku, String name, String price, int stock) {
        var p = new Product();
        p.setSku(sku); p.setName(name);
        p.setPrice(new BigDecimal(price)); p.setCurrency("EUR");
        p.setStock(stock); p.setActive(true);
        return p;
    }
    private OrderItem item(Product p, int qty) {
        var oi = new OrderItem();
        oi.setProduct(p); oi.setQuantity(qty);
        oi.setUnitPrice(p.getPrice()); oi.setCurrency(p.getCurrency());
        return oi;
    }
    private void saveOrder(Customer c, List<OrderItem> items) {
        var o = new Order();
        o.setCustomer(c); o.setCurrency("EUR");
        var total = BigDecimal.ZERO;
        for (var oi : items) {
            oi.setOrder(o);
            total = total.add(oi.getUnitPrice().multiply(BigDecimal.valueOf(oi.getQuantity())));
            o.getItems().add(oi);
        }
        o.setTotalAmount(total);
        orders.save(o);
    }
}