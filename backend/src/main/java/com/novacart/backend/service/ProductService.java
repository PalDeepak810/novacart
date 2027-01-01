package com.novacart.backend.service;

import com.novacart.backend.dto.common.PageResponse;
import com.novacart.backend.dto.product.ProductRequest;
import com.novacart.backend.dto.product.ProductResponse;
import org.springframework.data.domain.Pageable;

import java.util.UUID;

public interface ProductService {
    ProductResponse create(ProductRequest request);

    ProductResponse getById(UUID id);

    ProductResponse getBySlug(String slug);

    PageResponse<ProductResponse> getAllActive(Pageable pageable);

    PageResponse<ProductResponse> getByCategory(UUID categoryId, Pageable pageable);

    ProductResponse update(UUID id, ProductRequest request);

    void deactivate(UUID id);
}
