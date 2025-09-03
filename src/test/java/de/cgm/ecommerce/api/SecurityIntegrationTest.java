// src/test/java/de/cgm/ecommerce/api/SecurityIT.java
package de.cgm.ecommerce.api;

import de.cgm.ecommerce.testing.PostgresIntegrationTest;
import org.junit.jupiter.api.Test;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.web.servlet.MockMvc;

import org.springframework.beans.factory.annotation.Autowired;

import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.httpBasic;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@SpringBootTest
@AutoConfigureMockMvc
class SecurityIntegrationTest extends PostgresIntegrationTest
{
    @Autowired MockMvc mvc;

    @Test
    void unauthenticated_is401() throws Exception {
        mvc.perform(get("/api/v1/products")).andExpect(status().isUnauthorized());
    }

    @Test
    void reader_can_get_but_cannot_post() throws Exception {
        mvc.perform(get("/api/v1/products").with(httpBasic("reader","reader123")))
           .andExpect(status().isOk());
        mvc.perform(post("/api/v1/products").with(httpBasic("reader","reader123")))
           .andExpect(status().isForbidden());
    }
}