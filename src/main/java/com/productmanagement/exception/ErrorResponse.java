package com.productmanagement.exception;

import com.fasterxml.jackson.annotation.JsonInclude;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;
import java.util.Map;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
@JsonInclude(JsonInclude.Include.NON_NULL)
@Schema(description = "Standard error response body")
public class ErrorResponse {

    @Schema(example = "2025-01-01T12:00:00")
    private LocalDateTime timestamp;

    @Schema(example = "404")
    private int status;

    @Schema(example = "Not Found")
    private String error;

    @Schema(example = "Product not found with id: 99")
    private String message;

    @Schema(example = "/api/products/99")
    private String path;

    @Schema(description = "Field-level validation errors (only for 400 responses)")
    private Map<String, String> fieldErrors;
}
