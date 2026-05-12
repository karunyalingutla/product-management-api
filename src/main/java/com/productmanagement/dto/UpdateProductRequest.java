package com.productmanagement.dto;

import com.productmanagement.validation.NonNegativeStock;
import com.productmanagement.validation.PositivePrice;
import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
@Schema(description = "Payload for fully updating an existing product")
public class UpdateProductRequest {

    @Schema(example = "Wireless Mouse Pro", description = "Updated product name")
    @NotBlank(message = "Product name is required")
    @Size(max = 100, message = "Name must not exceed 100 characters")
    private String name;

    @Schema(example = "Upgraded ergonomic mouse with silent clicks.",
            description = "Updated description")
    @Size(max = 500, message = "Description must not exceed 500 characters")
    private String description;

    @Schema(example = "39.99", description = "Updated price — must be greater than zero")
    @PositivePrice
    private BigDecimal price;

    @Schema(example = "75", description = "Updated stock quantity — must be zero or greater")
    @NonNegativeStock
    private Integer stockQuantity;
}
