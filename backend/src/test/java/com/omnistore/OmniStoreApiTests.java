package com.omnistore;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.omnistore.dto.*;
import com.omnistore.model.CategoryAttributeField;
import com.omnistore.model.ThemeConfig;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.MvcResult;

import java.math.BigDecimal;
import java.util.List;
import java.util.Map;

import static org.hamcrest.Matchers.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@SpringBootTest
@AutoConfigureMockMvc
@ActiveProfiles("test")
class OmniStoreApiTests {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private ObjectMapper objectMapper;

    @Test
    void shouldSupportFullRound1AndRound2FlowsWithAuthOrdersAndAdminCrud() throws Exception {
        // 1. Public storefront endpoints work without authentication
        mockMvc.perform(get("/api/store/config"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.shopName", is("ATELIER NOIR")))
                .andExpect(jsonPath("$.activePreset", is("FASHION")));

        MvcResult productsResult = mockMvc.perform(get("/api/products"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$", hasSize(6)))
                .andReturn();

        JsonNode productsJson = objectMapper.readTree(productsResult.getResponse().getContentAsString());
        long firstProductId = productsJson.get(0).get("id").asLong();
        int initialStock = productsJson.get(0).get("stockQuantity").asInt();

        // 2. Public customer checkout deducts stock & creates order
        CreateOrderRequest orderReq = new CreateOrderRequest(
                "Nguyễn Văn A",
                "0909123456",
                "123 Lê Lợi, Quận 1, TP.HCM",
                "Giao giờ hành chính",
                List.of(new CreateOrderRequest.OrderItemRequest(
                        firstProductId,
                        2,
                        Map.of("Kích cỡ", "M", "Màu sắc", "Đen tuyền")
                ))
        );

        MvcResult orderResult = mockMvc.perform(post("/api/orders")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(orderReq)))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.orderCode", startsWith("ORD-")))
                .andExpect(jsonPath("$.status", is("PENDING")))
                .andExpect(jsonPath("$.items", hasSize(1)))
                .andReturn();

        long createdOrderId = objectMapper.readTree(orderResult.getResponse().getContentAsString()).get("id").asLong();

        // Verify stock was deducted and product cache evicted
        mockMvc.perform(get("/api/products/" + firstProductId))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.stockQuantity", is(initialStock - 2)));

        // 3. Admin endpoints reject unauthenticated requests with 401
        mockMvc.perform(get("/api/admin/orders"))
                .andExpect(status().isUnauthorized());
        mockMvc.perform(post("/api/store/presets/TECH"))
                .andExpect(status().isUnauthorized());

        // 4. Login with default seeded admin account (admin / admin123)
        MvcResult loginResult = mockMvc.perform(post("/api/auth/login")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(new LoginRequest("admin", "admin123"))))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.token", not(emptyString())))
                .andExpect(jsonPath("$.username", is("admin")))
                .andReturn();

        String token = objectMapper.readTree(loginResult.getResponse().getContentAsString()).get("token").asText();
        String bearer = "Bearer " + token;

        // 5. Admin lists orders and updates status
        mockMvc.perform(get("/api/admin/orders").header("Authorization", bearer))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$", hasSize(greaterThanOrEqualTo(1))));

        mockMvc.perform(patch("/api/admin/orders/" + createdOrderId + "/status")
                        .header("Authorization", bearer)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(new UpdateOrderStatusRequest("CONFIRMED"))))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.status", is("CONFIRMED")));

        // 6. Admin creates a category with custom attribute schema + creates a product in it
        SaveCategoryRequest catReq = new SaveCategoryRequest(
                "Giày Dép",
                null,
                "Giày da và sneaker tối giản",
                "👟",
                5,
                List.of(new CategoryAttributeField("Size giày", "multi", "39, 40, 41", List.of("39", "40", "41"))),
                true
        );

        MvcResult catResult = mockMvc.perform(post("/api/admin/categories")
                        .header("Authorization", bearer)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(catReq)))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.name", is("Giày Dép")))
                .andExpect(jsonPath("$.attributeSchema", hasSize(1)))
                .andReturn();

        long newCategoryId = objectMapper.readTree(catResult.getResponse().getContentAsString()).get("id").asLong();

        SaveProductRequest prodReq = new SaveProductRequest(
                newCategoryId,
                "Sneaker Da Trắng Minimal",
                null,
                "Giày da bò thật êm chân",
                new BigDecimal("1650000"),
                new BigDecimal("1950000"),
                "VND",
                "https://images.unsplash.com/photo-1549298916-b41d501d3772?auto=format&fit=crop&w=800&q=80",
                List.of(),
                Map.of("Size giày", List.of("39", "40", "41")),
                15,
                true,
                true
        );

        mockMvc.perform(post("/api/admin/products")
                        .header("Authorization", bearer)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(prodReq)))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.name", is("Sneaker Da Trắng Minimal")));

        // Verify storefront cache was evicted and shows 7 products now
        mockMvc.perform(get("/api/products"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$", hasSize(7)));

        // 7. Authenticated live customizer & preset switch
        UpdateStoreConfigRequest updateReq = new UpdateStoreConfigRequest(
                "MY CUSTOM SHOP",
                "Slogan mới toanh",
                "",
                new ThemeConfig("streetwear", "#ef4444", "#f59e0b", "#ffffff", "#f4f4f5", "#111111", "Space Grotesk", 4, "grid"),
                List.of(),
                null
        );

        mockMvc.perform(put("/api/store/config")
                        .header("Authorization", bearer)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(updateReq)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.shopName", is("MY CUSTOM SHOP")));

        mockMvc.perform(post("/api/store/presets/TECH").header("Authorization", bearer))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.activePreset", is("TECH")));
    }
}
