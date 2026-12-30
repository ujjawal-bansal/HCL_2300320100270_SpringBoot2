package com.example.demo.shop;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.transaction.annotation.Transactional;
import tools.jackson.databind.json.JsonMapper;

import java.util.UUID;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@SpringBootTest
@AutoConfigureMockMvc
@Transactional
class ShopApiTest {
    @Autowired MockMvc mvc;
    @Autowired ProductRepository products;

    @Test
    void cartCheckoutAndCancellationPreserveTotalsAndRestoreStock() throws Exception {
        String email = UUID.randomUUID() + "@example.test";
        String registration = """
                {"name":"Test customer","email":"%s","address":"Home"}
                """.formatted(email);
        var customer = mvc.perform(post("/api/customers/register").contentType("application/json").content(registration))
                .andExpect(status().isOk()).andExpect(jsonPath("$.message").value("Customer registered"))
                .andReturn().getResponse();
        var json = new JsonMapper();
        long id = json.readTree(customer.getContentAsString()).get("customer").get("id").asLong();
        mvc.perform(post("/api/customers/register").contentType("application/json").content(registration))
                .andExpect(status().isConflict());

        Product product = products.create("Sample", "Test", 1.25, "general", 3);
        String cart = "/api/customers/" + id + "/cart";
        String item = """
                {"productId":%d,"quantity":2}
                """.formatted(product.id());
        mvc.perform(post(cart + "/items").contentType("application/json").content(item))
                .andExpect(status().isOk()).andExpect(jsonPath("$.totalItems").value(2))
                .andExpect(jsonPath("$.grandTotal").value(2.5)).andExpect(jsonPath("$.items[0].stock").value(3));
        mvc.perform(post(cart + "/items").contentType("application/json").content(item))
                .andExpect(status().isConflict());
        var checkout = mvc.perform(post("/api/checkout").contentType("application/json")
                        .content("{\"customerId\":" + id + ",\"address\":\"Office\"}"))
                .andExpect(status().isOk()).andExpect(jsonPath("$.order.status").value("PLACED"))
                .andExpect(jsonPath("$.order.address").value("Office")).andExpect(jsonPath("$.order.total").value(2.5))
                .andReturn().getResponse();
        long order = json.readTree(checkout.getContentAsString()).get("order").get("id").asLong();
        assertEquals(1, products.findById(product.id()).stock());
        mvc.perform(get(cart)).andExpect(jsonPath("$.totalItems").value(0));
        mvc.perform(get("/api/orders").param("email", email))
                .andExpect(jsonPath("$[0].items[0].quantity").value(2));
        String cancel = "/api/orders/" + order + "/cancel";
        mvc.perform(post(cancel).contentType("application/json").content("{\"email\":\"other@example.test\"}"))
                .andExpect(status().isForbidden());
        assertEquals(1, products.findById(product.id()).stock());
        mvc.perform(post(cancel).contentType("application/json").content(registration))
                .andExpect(status().isOk()).andExpect(jsonPath("$.order.status").value("CANCELLED"));
        mvc.perform(post(cancel).contentType("application/json").content(registration))
                .andExpect(status().isConflict());
        assertEquals(3, products.findById(product.id()).stock());
    }

    @Test
    void productWritesStillRequireAdminHeader() throws Exception {
        mvc.perform(post("/api/products").contentType("application/json").content("{}"))
                .andExpect(status().isUnauthorized());
        mvc.perform(put("/api/products/1").header("X-Admin-Key", "invalid")
                        .contentType("application/json").content("{}"))
                .andExpect(status().isUnauthorized());
        mvc.perform(delete("/api/products/1")).andExpect(status().isUnauthorized());
    }
}
