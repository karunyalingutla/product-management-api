package com.productmanagement.service;

import com.productmanagement.dto.CreateProductRequest;
import com.productmanagement.dto.PagedResponse;
import com.productmanagement.dto.UpdateProductRequest;
import com.productmanagement.entity.Product;

public interface ProductService {

    PagedResponse<Product> getAllProducts(int page, int pageSize, String name);

    Product getProductById(Integer id);

    Product createProduct(CreateProductRequest request);

    Product updateProduct(Integer id, UpdateProductRequest request);

    void deleteProduct(Integer id);
}
