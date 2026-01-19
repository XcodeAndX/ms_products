package com.test.technical.ms_products.api.controller;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.test.technical.ms_products.api.advice.GlobalExceptionHandler;
import com.test.technical.ms_products.config.ApiKeyFilter;
import com.test.technical.ms_products.config.SecurityConfig;
import com.test.technical.ms_products.persistence.entity.ProductEntity;
import com.test.technical.ms_products.service.ProductService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.context.annotation.Import;
import org.springframework.http.MediaType;
import org.springframework.test.context.TestPropertySource;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;

import java.math.BigDecimal;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;


@WebMvcTest(controllers = ProductController.class)
@TestPropertySource(properties = {
        "security.api-key.header=X-API-KEY",
        "security.api-key.value=product-secret-key"
})
@Import({ApiKeyFilter.class, SecurityConfig.class, GlobalExceptionHandler.class})
class ProductControllerTest {
    private static final String API_KEY_HEADER = "X-API-KEY";
    private static final String API_KEY_VALUE = "product-secret-key";

    @Autowired
    private MockMvc mvc;

    @MockBean
    private ProductService service;

    @Test
    void create_withoutApiKey_shouldReturn401JsonApiErrors() throws Exception {
        String body = """
        {
          "data": {
            "type": "products",
            "attributes": { "name": "Mouse", "price": 120000.00 }
          }
        }
        """;

        mvc.perform(post("/products")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(body))
                .andExpect(status().isUnauthorized())
                .andExpect(jsonPath("$.errors[0].status").value("401"));
    }

    @Test
    void create_withApiKey_shouldReturn201JsonApi() throws Exception {
        ProductEntity saved = new ProductEntity(
                UUID.randomUUID(), "Mouse", new BigDecimal("120000.00")
        );

        when(service.create("Mouse", new BigDecimal("120000.00")))
                .thenReturn(saved);

        String body = """
        {
          "data": {
            "type": "products",
            "attributes": { "name": "Mouse", "price": 120000.00 }
          }
        }
        """;

        mvc.perform(post("/products")
                        .header(API_KEY_HEADER, API_KEY_VALUE)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(body))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.data.type").value("products"))
                .andExpect(jsonPath("$.data.id").isNotEmpty())
                .andExpect(jsonPath("$.data.attributes.name").value("Mouse"));
    }

}