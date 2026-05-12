package com.productmanagement.service;

import com.productmanagement.dto.CreateProductRequest;
import com.productmanagement.dto.PagedResponse;
import com.productmanagement.dto.UpdateProductRequest;
import com.productmanagement.entity.Product;
import com.productmanagement.exception.ProductNotFoundException;
import com.productmanagement.repository.ProductRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.data.domain.*;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

import static org.assertj.core.api.Assertions.*;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
@DisplayName("ProductServiceImpl — Unit Tests")
class ProductServiceTest {

    @Mock
    private ProductRepository productRepository;

    @InjectMocks
    private ProductServiceImpl productService;

    private Product sampleProduct;

    @BeforeEach
    void setup() {
        sampleProduct = Product.builder()
                .id(1)
                .name("Wireless Mouse")
                .description("Ergonomic mouse")
                .price(new BigDecimal("29.99"))
                .stockQuantity(100)
                .createdAt(LocalDateTime.of(2025, 1, 1, 10, 0))
                .updatedAt(LocalDateTime.of(2025, 1, 1, 10, 0))
                .build();
    }

    @Nested
    @DisplayName("getAllProducts()")
    class GetAllProducts {

        @Test
        @DisplayName("returns paged response with all products when no name filter")
        void returnsAllProductsWhenNoFilter() {
            Page<Product> page = new PageImpl<>(List.of(sampleProduct),
                    PageRequest.of(0, 10, Sort.by("id")), 1);
            when(productRepository.findAll(any(Pageable.class))).thenReturn(page);

            PagedResponse<Product> result = productService.getAllProducts(1, 10, null);

            assertThat(result.getContent()).hasSize(1);
            assertThat(result.getTotalElements()).isEqualTo(1);
            assertThat(result.getPage()).isEqualTo(1);
        }

        @Test
        @DisplayName("delegates to name-search method when name filter is present")
        void delegatesToNameSearchWhenFilterPresent() {
            Page<Product> page = new PageImpl<>(List.of(sampleProduct),
                    PageRequest.of(0, 10, Sort.by("id")), 1);
            when(productRepository.findByNameContainingIgnoreCase(eq("mouse"), any(Pageable.class)))
                    .thenReturn(page);

            PagedResponse<Product> result = productService.getAllProducts(1, 10, "mouse");

            assertThat(result.getContent()).hasSize(1);
            verify(productRepository).findByNameContainingIgnoreCase(eq("mouse"), any());
            verify(productRepository, never()).findAll(any(Pageable.class));
        }

        @Test
        @DisplayName("returns empty content when no products exist")
        void returnsEmptyWhenNoProducts() {
            Page<Product> emptyPage = new PageImpl<>(List.of(),
                    PageRequest.of(0, 10, Sort.by("id")), 0);
            when(productRepository.findAll(any(Pageable.class))).thenReturn(emptyPage);

            PagedResponse<Product> result = productService.getAllProducts(1, 10, null);

            assertThat(result.getContent()).isEmpty();
            assertThat(result.getTotalElements()).isZero();
        }
    }

    @Nested
    @DisplayName("getProductById()")
    class GetProductById {

        @Test
        @DisplayName("returns product when it exists")
        void returnsProductWhenExists() {
            when(productRepository.findById(1)).thenReturn(Optional.of(sampleProduct));

            Product result = productService.getProductById(1);

            assertThat(result.getId()).isEqualTo(1);
            assertThat(result.getName()).isEqualTo("Wireless Mouse");
        }

        @Test
        @DisplayName("throws ProductNotFoundException when product not found")
        void throwsNotFoundWhenMissing() {
            when(productRepository.findById(99)).thenReturn(Optional.empty());

            assertThatThrownBy(() -> productService.getProductById(99))
                    .isInstanceOf(ProductNotFoundException.class)
                    .hasMessageContaining("99");
        }
    }

    @Nested
    @DisplayName("createProduct()")
    class CreateProduct {

        @Test
        @DisplayName("saves and returns the new product with generated ID")
        void savesAndReturnsNewProduct() {
            CreateProductRequest req = CreateProductRequest.builder()
                    .name("Wireless Mouse")
                    .description("Ergonomic mouse")
                    .price(new BigDecimal("29.99"))
                    .stockQuantity(100)
                    .build();

            when(productRepository.save(any(Product.class))).thenReturn(sampleProduct);

            Product result = productService.createProduct(req);

            assertThat(result.getId()).isEqualTo(1);
            assertThat(result.getName()).isEqualTo("Wireless Mouse");
            assertThat(result.getPrice()).isEqualByComparingTo("29.99");

            verify(productRepository, times(1)).save(any(Product.class));
        }

        @Test
        @DisplayName("maps all request fields to the saved entity")
        void mapsAllFieldsCorrectly() {
            CreateProductRequest req = CreateProductRequest.builder()
                    .name("Keyboard")
                    .description("Mechanical keyboard")
                    .price(new BigDecimal("89.99"))
                    .stockQuantity(50)
                    .build();

            Product expected = Product.builder()
                    .id(2).name("Keyboard")
                    .description("Mechanical keyboard")
                    .price(new BigDecimal("89.99"))
                    .stockQuantity(50)
                    .createdAt(LocalDateTime.now())
                    .updatedAt(LocalDateTime.now())
                    .build();

            when(productRepository.save(any(Product.class))).thenReturn(expected);

            Product result = productService.createProduct(req);

            assertThat(result.getName()).isEqualTo("Keyboard");
            assertThat(result.getDescription()).isEqualTo("Mechanical keyboard");
            assertThat(result.getStockQuantity()).isEqualTo(50);
        }
    }

    @Nested
    @DisplayName("updateProduct()")
    class UpdateProduct {

        @Test
        @DisplayName("updates and returns the product when it exists")
        void updatesProductSuccessfully() {
            UpdateProductRequest req = UpdateProductRequest.builder()
                    .name("Updated Mouse")
                    .description("Silent mouse")
                    .price(new BigDecimal("39.99"))
                    .stockQuantity(75)
                    .build();

            Product updated = Product.builder()
                    .id(1).name("Updated Mouse")
                    .description("Silent mouse")
                    .price(new BigDecimal("39.99"))
                    .stockQuantity(75)
                    .createdAt(sampleProduct.getCreatedAt())
                    .updatedAt(LocalDateTime.now())
                    .build();

            when(productRepository.findById(1)).thenReturn(Optional.of(sampleProduct));
            when(productRepository.save(any(Product.class))).thenReturn(updated);

            Product result = productService.updateProduct(1, req);

            assertThat(result.getName()).isEqualTo("Updated Mouse");
            assertThat(result.getPrice()).isEqualByComparingTo("39.99");
            assertThat(result.getStockQuantity()).isEqualTo(75);
        }

        @Test
        @DisplayName("throws ProductNotFoundException when product to update is not found")
        void throwsNotFoundWhenProductMissing() {
            UpdateProductRequest req = UpdateProductRequest.builder()
                    .name("X").price(new BigDecimal("1.00")).stockQuantity(0)
                    .build();

            when(productRepository.findById(99)).thenReturn(Optional.empty());

            assertThatThrownBy(() -> productService.updateProduct(99, req))
                    .isInstanceOf(ProductNotFoundException.class)
                    .hasMessageContaining("99");

            verify(productRepository, never()).save(any());
        }
    }

    @Nested
    @DisplayName("deleteProduct()")
    class DeleteProduct {

        @Test
        @DisplayName("deletes product when it exists")
        void deletesProductWhenExists() {
            when(productRepository.existsById(1)).thenReturn(true);
            doNothing().when(productRepository).deleteById(1);

            assertThatCode(() -> productService.deleteProduct(1)).doesNotThrowAnyException();

            verify(productRepository).deleteById(1);
        }

        @Test
        @DisplayName("throws ProductNotFoundException when product to delete is not found")
        void throwsNotFoundWhenMissing() {
            when(productRepository.existsById(99)).thenReturn(false);

            assertThatThrownBy(() -> productService.deleteProduct(99))
                    .isInstanceOf(ProductNotFoundException.class)
                    .hasMessageContaining("99");

            verify(productRepository, never()).deleteById(any());
        }
    }
}
