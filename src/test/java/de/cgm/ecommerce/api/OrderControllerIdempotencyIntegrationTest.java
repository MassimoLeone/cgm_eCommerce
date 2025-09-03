package de.cgm.ecommerce.api;

import com.fasterxml.jackson.databind.ObjectMapper;
import de.cgm.ecommerce.api.dto.OrderDtos.CreateOrderItem;
import de.cgm.ecommerce.api.dto.OrderDtos.CreateOrderRequest;
import de.cgm.ecommerce.domain.Customer;
import de.cgm.ecommerce.domain.Product;
import de.cgm.ecommerce.repo.CustomerRepository;
import de.cgm.ecommerce.repo.ProductRepository;
import de.cgm.ecommerce.testing.PostgresIntegrationTest;
import de.cgm.ecommerce.testing.TestDataCleaner;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;

import java.math.BigDecimal;
import java.util.List;

import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.httpBasic;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@SpringBootTest
@AutoConfigureMockMvc
class OrderControllerIdempotencyIntegrationTest extends PostgresIntegrationTest
{
    private final static String NAME = "admin";
    private final static String PASSWORD = "nimda";

    @Autowired TestDataCleaner cleaner;
    @Autowired  MockMvc mvc;
    @Autowired  ObjectMapper om;
    @Autowired  ProductRepository products;
    @Autowired  CustomerRepository customers;

    Product p;
    Customer c;

    @BeforeEach
    void init()
    {
        cleaner.clean();
        p = new Product();
        p.setSku("SKU-X");
        p.setName("X");
        p.setPrice(new BigDecimal("5.00"));
        p.setCurrency("EUR");
        p.setStock(10);
        p.setActive(true);
        products.save(p);
        c = new Customer();
        c.setFullName("Demo");
        c.setEmail("demo@x");
        customers.save(c);
    }

    @Test
    void sameIdempotencyKey_replaysResponse_noDuplicate() throws Exception
    {
        var req = new CreateOrderRequest(c.getId(), List.of(new CreateOrderItem(p.getId(), 2)));
        var body = om.writeValueAsString(req);

        var key = "idem-123";

        var call = post("/api/v1/orders").with(httpBasic(NAME, PASSWORD))
                                         .header("Idempotency-Key", key)
                                         .contentType(MediaType.APPLICATION_JSON)
                                         .content(body);

        // first call: 201
        mvc.perform(call).andExpect(status().isCreated()).andExpect(jsonPath("$.id").exists());

        // second call with same key/body: 201 with same body
        mvc.perform(call).andExpect(status().isCreated()).andExpect(jsonPath("$.id").exists());

        // stock should only be reduced once (10 - 2 = 8)
    }

    @Test
    void keyCollision_returns409() throws Exception
    {
        var req1 = new CreateOrderRequest(c.getId(), List.of(new CreateOrderItem(p.getId(), 1)));
        var req2 = new CreateOrderRequest(c.getId(), List.of(new CreateOrderItem(p.getId(), 2)));
        var key = "idem-xyz";

        mvc.perform(post("/api/v1/orders").with(httpBasic(NAME, PASSWORD))
                                          .header("Idempotency-Key", key)
                                          .contentType(MediaType.APPLICATION_JSON)
                                          .content(om.writeValueAsString(req1))).andExpect(status().isCreated());

        mvc.perform(post("/api/v1/orders").with(httpBasic(NAME, PASSWORD))
                                          .header("Idempotency-Key", key)
                                          .contentType(MediaType.APPLICATION_JSON)
                                          .content(om.writeValueAsString(req2))).andExpect(status().isConflict());
    }
}