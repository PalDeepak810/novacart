package com.novacart.backend.service;

import com.novacart.backend.dto.category.CategoryRequest;
import com.novacart.backend.dto.category.CategoryResponse;
import com.novacart.backend.dto.common.PageResponse;
import org.springframework.data.domain.Pageable;

import java.util.UUID;

public interface CategoryService {
    CategoryResponse create(CategoryRequest request);

    CategoryResponse getById(UUID id);

    CategoryResponse getBySlug(String slug);

    PageResponse<CategoryResponse> getAllActive(Pageable pageable);

    CategoryResponse update(UUID id, CategoryRequest request);

    void deactivate(UUID id);
}
