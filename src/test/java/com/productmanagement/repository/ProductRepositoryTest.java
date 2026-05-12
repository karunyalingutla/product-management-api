package com.productmanagement.repository;

import com.productmanagement.entity.Product;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.orm.jpa.DataJpaTest;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Sort;
import org.springframework.test.context.ActiveProfiles;

import java.math.BigDecimal;

import static org.assertj.core.api.Assertions.*;


@DataJpaTest
@ActiveProfiles("test")
@DisplayName("ProductRepository — JPA Slice Tests")
class ProductRepositoryTest {

    @Autowired
    private ProductRepository productRepository;

    private Product mouse;
    @SuppressWarnings("unused")
	private Product keyboard;

    @BeforeEach
    void seedData() {
        mouse = productRepository.save(Product.builder()
                .name("Wireless Mouse")
                .description("Ergonomic mouse")
                .price(new BigDecimal("29.99"))
                .stockQuantity(100)
                .build());

        keyboard = productRepository.save(Product.builder()
                .name("Mechanical Keyboard")
                .description("Tactile keyboard")
                .price(new BigDecimal("89.99"))
                .stockQuantity(50)
                .build());
    }

    @AfterEach
    void cleanUp() {
        productRepository.deleteAll();
    }

    @Nested
    @DisplayName("Basic CRUD")
    class BasicCrud {

        @Test
        @DisplayName("save() — persists and assigns an ID")
        void savePersistsEntity() {
            Product saved = productRepository.save(Product.builder()
                    .name("USB Hub")
                    .price(new BigDecimal("19.99"))
                    .stockQuantity(200)
                    .build());

            assertThat(saved.getId()).isNotNull().isPositive();
            assertThat(saved.getName()).isEqualTo("USB Hub");
        }

        @Test
        @DisplayName("findById() — returns product when exists")
        void findByIdReturnsProduct() {
            var found = productRepository.findById(mouse.getId());
            assertThat(found).isPresent();
            assertThat(found.get().getName()).isEqualTo("Wireless Mouse");
        }

        @Test
        @DisplayName("findById() — returns empty when not found")
        void findByIdReturnsEmptyForMissingId() {
            var found = productRepository.findById(99999);
            assertThat(found).isEmpty();
        }

        @Test
        @DisplayName("findAll() — returns all seeded products")
        void findAllReturnsBothProducts() {
            assertThat(productRepository.findAll()).hasSize(2);
        }

        @Test
        @DisplayName("delete() — removes product from database")
        void deleteRemovesProduct() {
            productRepository.deleteById(mouse.getId());
            assertThat(productRepository.findById(mouse.getId())).isEmpty();
            assertThat(productRepository.findAll()).hasSize(1);
        }

        @Test
        @DisplayName("save() — updates existing product fields")
        void saveUpdatesExistingProduct() {
            mouse.setName("Gaming Mouse");
            mouse.setPrice(new BigDecimal("59.99"));
            Product updated = productRepository.save(mouse);

            assertThat(updated.getName()).isEqualTo("Gaming Mouse");
            assertThat(updated.getPrice()).isEqualByComparingTo("59.99");
        }
    }

    @Nested
    @DisplayName("Custom Query — findByNameContainingIgnoreCase()")
    class NameSearch {

        @Test
        @DisplayName("finds product by exact name (case-insensitive)")
        void findsByExactNameCaseInsensitive() {
            Page<Product> result = productRepository.findByNameContainingIgnoreCase(
                    "wireless mouse", PageRequest.of(0, 10));
            assertThat(result.getContent()).hasSize(1);
            assertThat(result.getContent().get(0).getName()).isEqualTo("Wireless Mouse");
        }

        @Test
        @DisplayName("finds products by partial name match")
        void findsByPartialName() {
            Page<Product> result = productRepository.findByNameContainingIgnoreCase(
                    "less", PageRequest.of(0, 10));
            assertThat(result.getContent()).hasSize(1);
            assertThat(result.getContent().get(0).getName()).containsIgnoringCase("less");
        }

        @Test
        @DisplayName("returns empty page when name does not match anything")
        void returnsEmptyPageWhenNoMatch() {
            Page<Product> result = productRepository.findByNameContainingIgnoreCase(
                    "nonexistent", PageRequest.of(0, 10));
            assertThat(result.getContent()).isEmpty();
            assertThat(result.getTotalElements()).isZero();
        }

        @Test
        @DisplayName("pagination — correctly splits results across pages")
        void paginationSplitsResults() {
            Page<Product> page1 = productRepository.findByNameContainingIgnoreCase(
                    "", PageRequest.of(0, 1, Sort.by("id")));
            assertThat(page1.getContent()).hasSize(1);
            assertThat(page1.getTotalElements()).isEqualTo(2);
            assertThat(page1.getTotalPages()).isEqualTo(2);
        }
    }

    @Nested
    @DisplayName("existsByNameIgnoreCase()")
    class ExistsByName {

        @Test
        @DisplayName("returns true when product with same name exists (case-insensitive)")
        void returnsTrueForExistingName() {
            assertThat(productRepository.existsByNameIgnoreCase("wireless mouse")).isTrue();
            assertThat(productRepository.existsByNameIgnoreCase("WIRELESS MOUSE")).isTrue();
        }

        @Test
        @DisplayName("returns false for a name that does not exist")
        void returnsFalseForNonExistentName() {
            assertThat(productRepository.existsByNameIgnoreCase("Nonexistent Product")).isFalse();
        }
    }

    @Nested
    @DisplayName("Automatic Timestamps")
    class Timestamps {

        @Test
        @DisplayName("createdAt and updatedAt are auto-set on save")
        void timestampsAreAutoSetOnSave() {
            assertThat(mouse.getCreatedAt()).isNotNull();
            assertThat(mouse.getUpdatedAt()).isNotNull();
        }

        @Test
        @DisplayName("createdAt stays the same after an update")
        void createdAtDoesNotChangeOnUpdate() {
            var originalCreatedAt = mouse.getCreatedAt();
            mouse.setName("Updated");
            productRepository.saveAndFlush(mouse);

            var reloaded = productRepository.findById(mouse.getId()).orElseThrow();
            assertThat(reloaded.getCreatedAt()).isEqualTo(originalCreatedAt);
        }
    }
}
