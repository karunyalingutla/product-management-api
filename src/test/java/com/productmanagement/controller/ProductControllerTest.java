package com.productmanagement.controller;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.productmanagement.dto.CreateProductRequest;
import com.productmanagement.dto.UpdateProductRequest;
import com.productmanagement.entity.Product;
import com.productmanagement.exception.ProductNotFoundException;
import com.productmanagement.service.ProductService;
import com.productmanagement.dto.PagedResponse;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;

import static org.hamcrest.Matchers.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@WebMvcTest(ProductController.class)
@DisplayName("ProductController — HTTP Layer Tests")
class ProductControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private ObjectMapper objectMapper;

    @MockBean
    private ProductService productService;

    // Helper: build a sample Product entity
    private Product buildProduct(int id, String name, BigDecimal price, int stock) {
        return Product.builder()
                .id(id)
                .name(name)
                .description("Sample description")
                .price(price)
                .stockQuantity(stock)
                .createdAt(LocalDateTime.of(2025, 1, 1, 10, 0))
                .updatedAt(LocalDateTime.of(2025, 1, 1, 10, 0))
                .build();
    }

    // GET /api/products
    @Nested
    @DisplayName("GET /api/products")
    class GetAllProducts {

        @Test
        @DisplayName("200 — returns paginated list")
        void returnsOkWithProducts() throws Exception {
            Product p1 = buildProduct(1, "Wireless Mouse", new BigDecimal("29.99"), 100);
            Product p2 = buildProduct(2, "Keyboard", new BigDecimal("89.99"), 50);

            PagedResponse<Product> pagedResponse = PagedResponse.<Product>builder()
                    .content(List.of(p1, p2))
                    .page(1).pageSize(10)
                    .totalElements(2).totalPages(1).last(true)
                    .build();

            when(productService.getAllProducts(1, 10, null)).thenReturn(pagedResponse);

            mockMvc.perform(get("/api/products")
                            .contentType(MediaType.APPLICATION_JSON))
                    .andExpect(status().isOk())
                    .andExpect(jsonPath("$.content", hasSize(2)))
                    .andExpect(jsonPath("$.totalElements", is(2)))
                    .andExpect(jsonPath("$.page", is(1)))
                    .andExpect(jsonPath("$.content[0].name", is("Wireless Mouse")))
                    .andExpect(jsonPath("$.content[1].name", is("Keyboard")));
        }

        @Test
        @DisplayName("200 — name filter is forwarded to service")
        void nameFilterIsForwarded() throws Exception {
            Product p = buildProduct(1, "Wireless Mouse", new BigDecimal("29.99"), 100);

            PagedResponse<Product> pagedResponse = PagedResponse.<Product>builder()
                    .content(List.of(p))
                    .page(1).pageSize(10)
                    .totalElements(1).totalPages(1).last(true)
                    .build();

            when(productService.getAllProducts(1, 10, "Wireless")).thenReturn(pagedResponse);

            mockMvc.perform(get("/api/products").param("name", "Wireless"))
                    .andExpect(status().isOk())
                    .andExpect(jsonPath("$.content", hasSize(1)))
                    .andExpect(jsonPath("$.content[0].name", is("Wireless Mouse")));
        }

        @Test
        @DisplayName("200 — empty list when no products exist")
        void returnsEmptyList() throws Exception {
            PagedResponse<Product> empty = PagedResponse.<Product>builder()
                    .content(List.of())
                    .page(1).pageSize(10).totalElements(0).totalPages(0).last(true)
                    .build();

            when(productService.getAllProducts(1, 10, null)).thenReturn(empty);

            mockMvc.perform(get("/api/products"))
                    .andExpect(status().isOk())
                    .andExpect(jsonPath("$.content", hasSize(0)))
                    .andExpect(jsonPath("$.totalElements", is(0)));
        }
    }

    // GET /api/products/{id}
    @Nested
    @DisplayName("GET /api/products/{id}")
    class GetProductById {

        @Test
        @DisplayName("200 — returns product when found")
        void returnsProductWhenFound() throws Exception {
            Product p = buildProduct(1, "Wireless Mouse", new BigDecimal("29.99"), 100);
            when(productService.getProductById(1)).thenReturn(p);

            mockMvc.perform(get("/api/products/1"))
                    .andExpect(status().isOk())
                    .andExpect(jsonPath("$.id", is(1)))
                    .andExpect(jsonPath("$.name", is("Wireless Mouse")))
                    .andExpect(jsonPath("$.price", is(29.99)))
                    .andExpect(jsonPath("$.stockQuantity", is(100)));
        }

        @Test
        @DisplayName("404 — returns error when product not found")
        void returns404WhenNotFound() throws Exception {
            when(productService.getProductById(99))
                    .thenThrow(new ProductNotFoundException(99));

            mockMvc.perform(get("/api/products/99"))
                    .andExpect(status().isNotFound())
                    .andExpect(jsonPath("$.status", is(404)))
                    .andExpect(jsonPath("$.message", containsString("99")));
        }
    }

    // POST /api/products
    @Nested
    @DisplayName("POST /api/products")
    class CreateProduct {

        @Test
        @DisplayName("201 — creates product with valid payload")
        void createsProductSuccessfully() throws Exception {
            CreateProductRequest req = CreateProductRequest.builder()
                    .name("Wireless Mouse")
                    .description("Ergonomic mouse")
                    .price(new BigDecimal("29.99"))
                    .stockQuantity(150)
                    .build();

            Product saved = buildProduct(1, "Wireless Mouse", new BigDecimal("29.99"), 150);
            when(productService.createProduct(any(CreateProductRequest.class))).thenReturn(saved);

            mockMvc.perform(post("/api/products")
                            .contentType(MediaType.APPLICATION_JSON)
                            .content(objectMapper.writeValueAsString(req)))
                    .andExpect(status().isCreated())
                    .andExpect(jsonPath("$.id", is(1)))
                    .andExpect(jsonPath("$.name", is("Wireless Mouse")))
                    .andExpect(jsonPath("$.price", is(29.99)))
                    .andExpect(jsonPath("$.stockQuantity", is(150)));
        }

        @Test
        @DisplayName("400 — rejects missing product name")
        void rejectsMissingName() throws Exception {
            CreateProductRequest req = CreateProductRequest.builder()
                    .price(new BigDecimal("29.99"))
                    .stockQuantity(10)
                    .build();

            mockMvc.perform(post("/api/products")
                            .contentType(MediaType.APPLICATION_JSON)
                            .content(objectMapper.writeValueAsString(req)))
                    .andExpect(status().isBadRequest())
                    .andExpect(jsonPath("$.fieldErrors.name", notNullValue()));
        }

        @Test
        @DisplayName("400 — rejects blank product name")
        void rejectsBlankName() throws Exception {
            CreateProductRequest req = CreateProductRequest.builder()
                    .name("   ")
                    .price(new BigDecimal("29.99"))
                    .stockQuantity(10)
                    .build();

            mockMvc.perform(post("/api/products")
                            .contentType(MediaType.APPLICATION_JSON)
                            .content(objectMapper.writeValueAsString(req)))
                    .andExpect(status().isBadRequest())
                    .andExpect(jsonPath("$.fieldErrors.name", notNullValue()));
        }

        @Test
        @DisplayName("400 — rejects zero price (custom validator)")
        void rejectsZeroPrice() throws Exception {
            CreateProductRequest req = CreateProductRequest.builder()
                    .name("Test")
                    .price(BigDecimal.ZERO)
                    .stockQuantity(10)
                    .build();

            mockMvc.perform(post("/api/products")
                            .contentType(MediaType.APPLICATION_JSON)
                            .content(objectMapper.writeValueAsString(req)))
                    .andExpect(status().isBadRequest())
                    .andExpect(jsonPath("$.fieldErrors.price", notNullValue()));
        }

        @Test
        @DisplayName("400 — rejects negative price (custom validator)")
        void rejectsNegativePrice() throws Exception {
            CreateProductRequest req = CreateProductRequest.builder()
                    .name("Test")
                    .price(new BigDecimal("-5.00"))
                    .stockQuantity(10)
                    .build();

            mockMvc.perform(post("/api/products")
                            .contentType(MediaType.APPLICATION_JSON)
                            .content(objectMapper.writeValueAsString(req)))
                    .andExpect(status().isBadRequest())
                    .andExpect(jsonPath("$.fieldErrors.price", notNullValue()));
        }

        @Test
        @DisplayName("400 — rejects negative stock quantity (custom validator)")
        void rejectsNegativeStock() throws Exception {
            CreateProductRequest req = CreateProductRequest.builder()
                    .name("Test")
                    .price(new BigDecimal("10.00"))
                    .stockQuantity(-1)
                    .build();

            mockMvc.perform(post("/api/products")
                            .contentType(MediaType.APPLICATION_JSON)
                            .content(objectMapper.writeValueAsString(req)))
                    .andExpect(status().isBadRequest())
                    .andExpect(jsonPath("$.fieldErrors.stockQuantity", notNullValue()));
        }

        @Test
        @DisplayName("201 — zero stock quantity is valid (product exists but out-of-stock)")
        void acceptsZeroStock() throws Exception {
            CreateProductRequest req = CreateProductRequest.builder()
                    .name("Out of Stock Item")
                    .price(new BigDecimal("9.99"))
                    .stockQuantity(0)
                    .build();

            Product saved = buildProduct(5, "Out of Stock Item", new BigDecimal("9.99"), 0);
            when(productService.createProduct(any())).thenReturn(saved);

            mockMvc.perform(post("/api/products")
                            .contentType(MediaType.APPLICATION_JSON)
                            .content(objectMapper.writeValueAsString(req)))
                    .andExpect(status().isCreated())
                    .andExpect(jsonPath("$.stockQuantity", is(0)));
        }

        @Test
        @DisplayName("400 — rejects name longer than 100 characters")
        void rejectsNameTooLong() throws Exception {
            CreateProductRequest req = CreateProductRequest.builder()
                    .name("A".repeat(101))
                    .price(new BigDecimal("10.00"))
                    .stockQuantity(5)
                    .build();

            mockMvc.perform(post("/api/products")
                            .contentType(MediaType.APPLICATION_JSON)
                            .content(objectMapper.writeValueAsString(req)))
                    .andExpect(status().isBadRequest())
                    .andExpect(jsonPath("$.fieldErrors.name", notNullValue()));
        }
    }

    // PUT /api/products/{id}
    @Nested
    @DisplayName("PUT /api/products/{id}")
    class UpdateProduct {

        @Test
        @DisplayName("200 — updates product with valid payload")
        void updatesProductSuccessfully() throws Exception {
            UpdateProductRequest req = UpdateProductRequest.builder()
                    .name("Updated Mouse")
                    .description("Upgraded ergonomic mouse")
                    .price(new BigDecimal("39.99"))
                    .stockQuantity(75)
                    .build();

            Product updated = buildProduct(1, "Updated Mouse", new BigDecimal("39.99"), 75);
            when(productService.updateProduct(eq(1), any(UpdateProductRequest.class))).thenReturn(updated);

            mockMvc.perform(put("/api/products/1")
                            .contentType(MediaType.APPLICATION_JSON)
                            .content(objectMapper.writeValueAsString(req)))
                    .andExpect(status().isOk())
                    .andExpect(jsonPath("$.name", is("Updated Mouse")))
                    .andExpect(jsonPath("$.price", is(39.99)))
                    .andExpect(jsonPath("$.stockQuantity", is(75)));
        }

        @Test
        @DisplayName("404 — returns error when product not found")
        void returns404WhenNotFound() throws Exception {
            UpdateProductRequest req = UpdateProductRequest.builder()
                    .name("Test")
                    .price(new BigDecimal("10.00"))
                    .stockQuantity(5)
                    .build();

            when(productService.updateProduct(eq(99), any()))
                    .thenThrow(new ProductNotFoundException(99));

            mockMvc.perform(put("/api/products/99")
                            .contentType(MediaType.APPLICATION_JSON)
                            .content(objectMapper.writeValueAsString(req)))
                    .andExpect(status().isNotFound())
                    .andExpect(jsonPath("$.status", is(404)));
        }

        @Test
        @DisplayName("400 — rejects invalid price on update")
        void rejectsInvalidPriceOnUpdate() throws Exception {
            UpdateProductRequest req = UpdateProductRequest.builder()
                    .name("Test")
                    .price(new BigDecimal("-1.00"))
                    .stockQuantity(5)
                    .build();

            mockMvc.perform(put("/api/products/1")
                            .contentType(MediaType.APPLICATION_JSON)
                            .content(objectMapper.writeValueAsString(req)))
                    .andExpect(status().isBadRequest())
                    .andExpect(jsonPath("$.fieldErrors.price", notNullValue()));
        }
    }

    // DELETE /api/products/{id}
    @Nested
    @DisplayName("DELETE /api/products/{id}")
    class DeleteProduct {

        @Test
        @DisplayName("204 — deletes product successfully")
        void deletesProductSuccessfully() throws Exception {
            doNothing().when(productService).deleteProduct(1);

            mockMvc.perform(delete("/api/products/1"))
                    .andExpect(status().isNoContent());

            verify(productService, times(1)).deleteProduct(1);
        }

        @Test
        @DisplayName("404 — returns error when product not found")
        void returns404WhenNotFound() throws Exception {
            doThrow(new ProductNotFoundException(99)).when(productService).deleteProduct(99);

            mockMvc.perform(delete("/api/products/99"))
                    .andExpect(status().isNotFound())
                    .andExpect(jsonPath("$.status", is(404)))
                    .andExpect(jsonPath("$.message", containsString("99")));
        }
    }
}
