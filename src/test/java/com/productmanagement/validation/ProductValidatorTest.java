package com.productmanagement.validation;

import jakarta.validation.ConstraintViolation;
import jakarta.validation.Validation;
import jakarta.validation.Validator;
import jakarta.validation.ValidatorFactory;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import java.math.BigDecimal;
import java.util.Set;

import static org.assertj.core.api.Assertions.assertThat;

@DisplayName("Custom Validator Tests")
class ProductValidatorTest {

    private static Validator validator;

    static class ProductBean {
        @PositivePrice
        BigDecimal price;

        @NonNegativeStock
        Integer stockQuantity;

        ProductBean(BigDecimal price, Integer stockQuantity) {
            this.price = price;
            this.stockQuantity = stockQuantity;
        }
    }

    @BeforeAll
    static void setupValidator() {
        ValidatorFactory factory = Validation.buildDefaultValidatorFactory();
        validator = factory.getValidator();
    }

    @Test
    @DisplayName("@PositivePrice — accepts price greater than zero")
    void positivePriceAcceptsPositiveValue() {
        ProductBean bean = new ProductBean(new BigDecimal("0.01"), 0);
        Set<ConstraintViolation<ProductBean>> violations = validator.validate(bean);
        assertThat(violations).extracting("propertyPath")
                .map(Object::toString)
                .doesNotContain("price");
    }

    @Test
    @DisplayName("@PositivePrice — rejects price equal to zero")
    void positivePriceRejectsZero() {
        ProductBean bean = new ProductBean(BigDecimal.ZERO, 0);
        Set<ConstraintViolation<ProductBean>> violations = validator.validate(bean);
        assertThat(violations).anyMatch(v -> v.getPropertyPath().toString().equals("price"));
    }

    @Test
    @DisplayName("@PositivePrice — rejects negative price")
    void positivePriceRejectsNegative() {
        ProductBean bean = new ProductBean(new BigDecimal("-100.00"), 0);
        Set<ConstraintViolation<ProductBean>> violations = validator.validate(bean);
        assertThat(violations).anyMatch(v -> v.getPropertyPath().toString().equals("price"));
    }

    @Test
    @DisplayName("@PositivePrice — rejects null price")
    void positivePriceRejectsNull() {
        ProductBean bean = new ProductBean(null, 0);
        Set<ConstraintViolation<ProductBean>> violations = validator.validate(bean);
        assertThat(violations).anyMatch(v -> v.getPropertyPath().toString().equals("price"));
    }

    @Test
    @DisplayName("@PositivePrice — error message is correct")
    void positivePriceHasCorrectErrorMessage() {
        ProductBean bean = new ProductBean(BigDecimal.ZERO, 0);
        Set<ConstraintViolation<ProductBean>> violations = validator.validate(bean);
        assertThat(violations)
                .filteredOn(v -> v.getPropertyPath().toString().equals("price"))
                .extracting(ConstraintViolation::getMessage)
                .containsExactly("Price must be greater than zero");
    }

    @Test
    @DisplayName("@NonNegativeStock — accepts stock equal to zero")
    void nonNegativeStockAcceptsZero() {
        ProductBean bean = new ProductBean(new BigDecimal("1.00"), 0);
        Set<ConstraintViolation<ProductBean>> violations = validator.validate(bean);
        assertThat(violations).extracting("propertyPath")
                .map(Object::toString)
                .doesNotContain("stockQuantity");
    }

    @Test
    @DisplayName("@NonNegativeStock — accepts positive stock")
    void nonNegativeStockAcceptsPositive() {
        ProductBean bean = new ProductBean(new BigDecimal("1.00"), 999);
        Set<ConstraintViolation<ProductBean>> violations = validator.validate(bean);
        assertThat(violations).extracting("propertyPath")
                .map(Object::toString)
                .doesNotContain("stockQuantity");
    }

    @Test
    @DisplayName("@NonNegativeStock — rejects negative stock")
    void nonNegativeStockRejectsNegative() {
        ProductBean bean = new ProductBean(new BigDecimal("1.00"), -1);
        Set<ConstraintViolation<ProductBean>> violations = validator.validate(bean);
        assertThat(violations).anyMatch(v -> v.getPropertyPath().toString().equals("stockQuantity"));
    }

    @Test
    @DisplayName("@NonNegativeStock — rejects null stock")
    void nonNegativeStockRejectsNull() {
        ProductBean bean = new ProductBean(new BigDecimal("1.00"), null);
        Set<ConstraintViolation<ProductBean>> violations = validator.validate(bean);
        assertThat(violations).anyMatch(v -> v.getPropertyPath().toString().equals("stockQuantity"));
    }

    @Test
    @DisplayName("@NonNegativeStock — error message is correct")
    void nonNegativeStockHasCorrectErrorMessage() {
        ProductBean bean = new ProductBean(new BigDecimal("1.00"), -5);
        Set<ConstraintViolation<ProductBean>> violations = validator.validate(bean);
        assertThat(violations)
                .filteredOn(v -> v.getPropertyPath().toString().equals("stockQuantity"))
                .extracting(ConstraintViolation::getMessage)
                .containsExactly("Stock quantity must be zero or greater");
    }
}
