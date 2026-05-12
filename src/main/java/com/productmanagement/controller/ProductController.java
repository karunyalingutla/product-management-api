package com.productmanagement.controller;

import com.productmanagement.dto.CreateProductRequest;
import com.productmanagement.dto.PagedResponse;
import com.productmanagement.dto.UpdateProductRequest;
import com.productmanagement.entity.Product;
import com.productmanagement.exception.ErrorResponse;
import com.productmanagement.service.ProductService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.media.Schema;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/products")
@RequiredArgsConstructor
@Tag(name = "Products", description = "CRUD operations for e-commerce products")
public class ProductController {

	private final ProductService productService;

	// GET /api/products

	@Operation(summary = "List all products", description = "Returns a paginated list of products. Optionally filter by name substring.")
	@ApiResponses({
			@ApiResponse(responseCode = "200", description = "Products retrieved successfully", content = @Content(schema = @Schema(implementation = PagedResponse.class))) })
	@GetMapping
	public ResponseEntity<PagedResponse<Product>> getAllProducts(
			@Parameter(description = "Page number (1-based)", example = "1") @RequestParam(defaultValue = "1") int page,

			@Parameter(description = "Items per page (max 100)", example = "10") @RequestParam(defaultValue = "10") int pageSize,

			@Parameter(description = "Filter by name substring (case-insensitive)", example = "mouse") @RequestParam(required = false) String name) {

		int safePageSize = Math.min(pageSize, 100);
		PagedResponse<Product> response = productService.getAllProducts(page, safePageSize, name);
		return ResponseEntity.ok(response);
	}

	// GET /api/products/{id}

	@Operation(summary = "Get product by ID", description = "Returns a single product. Responds with 404 if the product does not exist.")
	@ApiResponses({
			@ApiResponse(responseCode = "200", description = "Product found", content = @Content(schema = @Schema(implementation = Product.class))),
			@ApiResponse(responseCode = "404", description = "Product not found", content = @Content(schema = @Schema(implementation = ErrorResponse.class))) })
	@GetMapping("/{id}")
	public ResponseEntity<Product> getProductById(
			@Parameter(description = "Product ID", example = "1") @PathVariable Integer id) {

		return ResponseEntity.ok(productService.getProductById(id));
	}

	// POST /api/products

	@Operation(summary = "Create a new product", description = "Creates a product and returns it with HTTP 201. Validates all fields.")
	@ApiResponses({
			@ApiResponse(responseCode = "201", description = "Product created", content = @Content(schema = @Schema(implementation = Product.class))),
			@ApiResponse(responseCode = "400", description = "Validation failed", content = @Content(schema = @Schema(implementation = ErrorResponse.class))) })
	@PostMapping
	public ResponseEntity<Product> createProduct(@Valid @RequestBody CreateProductRequest request) {

		Product created = productService.createProduct(request);
		return ResponseEntity.status(HttpStatus.CREATED).body(created);
	}

	// PUT /api/products/{id}

	@Operation(summary = "Update an existing product", description = "Fully replaces a product's fields. Returns 404 if not found, 400 if validation fails.")
	@ApiResponses({
			@ApiResponse(responseCode = "200", description = "Product updated", content = @Content(schema = @Schema(implementation = Product.class))),
			@ApiResponse(responseCode = "400", description = "Validation failed", content = @Content(schema = @Schema(implementation = ErrorResponse.class))),
			@ApiResponse(responseCode = "404", description = "Product not found", content = @Content(schema = @Schema(implementation = ErrorResponse.class))) })
	@PutMapping("/{id}")
	public ResponseEntity<Product> updateProduct(
			@Parameter(description = "Product ID to update", example = "1") @PathVariable Integer id,
			@Valid @RequestBody UpdateProductRequest request) {

		return ResponseEntity.ok(productService.updateProduct(id, request));
	}

	// DELETE /api/products/{id}

	@Operation(summary = "Delete a product", description = "Deletes the product with the given ID. Returns 204 on success, 404 if not found.")
	@ApiResponses({ @ApiResponse(responseCode = "204", description = "Product deleted successfully"),
			@ApiResponse(responseCode = "404", description = "Product not found", content = @Content(schema = @Schema(implementation = ErrorResponse.class))) })
	@DeleteMapping("/{id}")
	public ResponseEntity<Void> deleteProduct(
			@Parameter(description = "Product ID to delete", example = "1") @PathVariable Integer id) {

		productService.deleteProduct(id);
		return ResponseEntity.noContent().build();
	}
}
