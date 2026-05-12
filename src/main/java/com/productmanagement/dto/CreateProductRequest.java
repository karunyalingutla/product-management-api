package com.productmanagement.dto;

import java.math.BigDecimal;

import com.productmanagement.validation.NonNegativeStock;
import com.productmanagement.validation.PositivePrice;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
@Schema(description = "Payload for creating a new product")
public class CreateProductRequest {

    @Schema(example = "Wireless Mouse", description = "Product name (max 100 chars)")
    @NotBlank(message = "Product name is required")
    @Size(max = 100, message = "Name must not exceed 100 characters")
    private String name;

    @Schema(example = "Ergonomic wireless mouse with 2.4GHz receiver.",
            description = "Optional product description (max 500 chars)")
    @Size(max = 500, message = "Description must not exceed 500 characters")
    private String description;

    @Schema(example = "29.99", description = "Price — must be greater than zero")
    @NotNull(message = "Price is required")
    @PositivePrice
    private BigDecimal price;

    @Schema(example = "150", description = "Units in stock — must be zero or greater")
    @NotNull(message = "Stock quantity is required")
    @NonNegativeStock
    private Integer stockQuantity;
}
