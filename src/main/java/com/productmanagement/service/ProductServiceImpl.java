package com.productmanagement.service;

import com.productmanagement.dto.CreateProductRequest;
import com.productmanagement.dto.PagedResponse;
import com.productmanagement.dto.UpdateProductRequest;
import com.productmanagement.entity.Product;
import com.productmanagement.exception.ProductNotFoundException;
import com.productmanagement.repository.ProductRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.StringUtils;

@Service
@RequiredArgsConstructor
@Slf4j
public class ProductServiceImpl implements ProductService {

    private final ProductRepository productRepository;

    @Override
    @Transactional(readOnly = true)
    public PagedResponse<Product> getAllProducts(int page, int pageSize, String name) {

        int zeroBasedPage = Math.max(page - 1, 0);
        Pageable pageable = PageRequest.of(zeroBasedPage, pageSize, Sort.by("id").ascending());

        Page<Product> productPage;
        if (StringUtils.hasText(name)) {
            log.debug("Filtering products by name containing '{}'", name);
            productPage = productRepository.findByNameContainingIgnoreCase(name, pageable);
        } else {
            productPage = productRepository.findAll(pageable);
        }

        return PagedResponse.<Product>builder()
                .content(productPage.getContent())
                .page(page)
                .pageSize(pageSize)
                .totalElements(productPage.getTotalElements())
                .totalPages(productPage.getTotalPages())
                .last(productPage.isLast())
                .build();
    }

    @Override
    @Transactional(readOnly = true)
    public Product getProductById(Integer id) {
        log.debug("Fetching product with id={}", id);
        return productRepository.findById(id)
                .orElseThrow(() -> new ProductNotFoundException(id));
    }

    @Override
    @Transactional
    public Product createProduct(CreateProductRequest request) {
        log.info("Creating product '{}'", request.getName());

        Product product = Product.builder()
                .name(request.getName())
                .description(request.getDescription())
                .price(request.getPrice())
                .stockQuantity(request.getStockQuantity())
                .build();

        Product saved = productRepository.save(product);
        log.info("Product created with id={}", saved.getId());
        return saved;
    }

    @Override
    @Transactional
    public Product updateProduct(Integer id, UpdateProductRequest request) {
        log.info("Updating product id={}", id);

        Product product = productRepository.findById(id)
                .orElseThrow(() -> new ProductNotFoundException(id));

        product.setName(request.getName());
        product.setDescription(request.getDescription());
        product.setPrice(request.getPrice());
        product.setStockQuantity(request.getStockQuantity());
      
        Product updated = productRepository.save(product);
        log.info("Product id={} updated successfully", id);
        return updated;
    }

    @Override
    @Transactional
    public void deleteProduct(Integer id) {
        log.info("Deleting product id={}", id);

		Product product = productRepository.findById(id).orElseThrow(() -> new ProductNotFoundException(id));
		productRepository.delete(product);
        log.info("Product id={} deleted successfully", id);
    }
}
