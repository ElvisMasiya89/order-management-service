package za.co.deepq.ordermanagementservice.controller;

import com.jayway.jsonpath.JsonPath;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.transaction.annotation.Transactional;
import za.co.deepq.ordermanagementservice.model.Product;
import za.co.deepq.ordermanagementservice.repository.ProductRepository;

import java.math.BigDecimal;

import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.httpBasic;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@SpringBootTest
@AutoConfigureMockMvc
@Transactional
class OrderControllerIntegrationTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private ProductRepository productRepository;

    private Product phone;
    private Product phoneCase;

    @BeforeEach
    void setUp() {
        phone = productRepository.save(new Product(null, "Phone", new BigDecimal("500.00")));
        phoneCase = productRepository.save(new Product(null, "Phone Case", new BigDecimal("25.00")));
    }

    @Test
    void createOrder_ReturnsCreatedWithCorrectTotal() throws Exception {
        // (500 * 2) + (25 * 3) = 1075
        String json = """
                {"items": [
                    {"productId": %d, "quantity": 2},
                    {"productId": %d, "quantity": 3}
                ]}
                """.formatted(phone.getId(), phoneCase.getId());

        mockMvc.perform(post("/api/orders")
                        .with(httpBasic("admin", "password"))
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(json))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.totalPrice").value(1075.00))
                .andExpect(jsonPath("$.items.length()").value(2))
                .andExpect(jsonPath("$.id").isNotEmpty())
                .andExpect(jsonPath("$.createdAt").isNotEmpty());
    }

    @Test
    void createOrder_ProductNotFound_Returns404() throws Exception {
        String json = """
                {"items": [{"productId": 999, "quantity": 1}]}
                """;

        mockMvc.perform(post("/api/orders")
                        .with(httpBasic("admin", "password"))
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(json))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.message").value("Product not found with id: 999"));
    }

    @Test
    void createOrder_EmptyItems_ReturnsBadRequest() throws Exception {
        String json = """
                {"items": []}
                """;

        mockMvc.perform(post("/api/orders")
                        .with(httpBasic("admin", "password"))
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(json))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.error").value("Validation Failed"));
    }

    @Test
    void createOrder_InvalidQuantity_ReturnsBadRequest() throws Exception {
        String json = """
                {"items": [{"productId": %d, "quantity": 0}]}
                """.formatted(phone.getId());

        mockMvc.perform(post("/api/orders")
                        .with(httpBasic("admin", "password"))
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(json))
                .andExpect(status().isBadRequest());
    }

    @Test
    void getOrderById_ReturnsOrder() throws Exception {
        String json = """
                {"items": [{"productId": %d, "quantity": 1}]}
                """.formatted(phone.getId());

        String response = mockMvc.perform(post("/api/orders")
                        .with(httpBasic("admin", "password"))
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(json))
                .andExpect(status().isCreated())
                .andReturn().getResponse().getContentAsString();

        Integer id = JsonPath.read(response, "$.id");

        mockMvc.perform(get("/api/orders/" + id)
                        .with(httpBasic("admin", "password")))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.totalPrice").value(500.00))
                .andExpect(jsonPath("$.items.length()").value(1));
    }

    @Test
    void getOrderById_NotFound_Returns404() throws Exception {
        mockMvc.perform(get("/api/orders/999")
                        .with(httpBasic("admin", "password")))
                .andExpect(status().isNotFound());
    }

    @Test
    void getAllOrders_ReturnsList() throws Exception {
        String json = """
                {"items": [{"productId": %d, "quantity": 1}]}
                """.formatted(phone.getId());

        mockMvc.perform(post("/api/orders")
                        .with(httpBasic("admin", "password"))
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(json))
                .andExpect(status().isCreated());

        mockMvc.perform(get("/api/orders")
                        .with(httpBasic("admin", "password")))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.length()").value(1));
    }

    @Test
    void getOrders_Unauthenticated_Returns401() throws Exception {
        mockMvc.perform(get("/api/orders"))
                .andExpect(status().isUnauthorized());
    }
}