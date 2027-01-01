package com.novacart.backend.service.impl;


import com.novacart.backend.dto.category.CategoryRequest;
import com.novacart.backend.dto.category.CategoryResponse;
import com.novacart.backend.dto.common.PageResponse;
import com.novacart.backend.entity.Category;
import com.novacart.backend.exception.ConflictException;
import com.novacart.backend.exception.ResourceNotFoundException;
import com.novacart.backend.mapper.CategoryMapper;
import com.novacart.backend.repository.CategoryRepository;
import com.novacart.backend.service.CategoryService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.UUID;

@Slf4j
@Service
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class CategoryServiceImpl implements CategoryService {


    private final CategoryRepository categoryRepository;
    private final CategoryMapper categoryMapper;

    @Override
    @Transactional
    public CategoryResponse create(CategoryRequest request) {
        String normalizedSlug = request.slug().trim().toLowerCase();
        if (categoryRepository.existsBySlug(normalizedSlug)) {
            throw new ConflictException("Category with slug '" + normalizedSlug + "' already exists");
        }

        Category saved = categoryRepository.save(categoryMapper.toEntity(request));
        log.info("Created category id={} slug={}", saved.getId(), saved.getSlug());
        return categoryMapper.toResponse(saved);
    }

    @Override
    public CategoryResponse getById(UUID id) {
        return categoryMapper.toResponse(findCategoryOrThrow(id));
    }

    @Override
    public CategoryResponse getBySlug(String slug) {
        Category category = categoryRepository.findBySlug(slug).
                orElseThrow(()->new ResourceNotFoundException("Category not found for slug :"+slug));
        return categoryMapper.toResponse(category);
    }

    @Override
    public PageResponse<CategoryResponse> getAllActive(Pageable pageable) {
        Page<CategoryResponse> page = categoryRepository.findByActiveTrue(pageable)
                .map(categoryMapper::toResponse);
        return PageResponse.from(page);
    }

    @Override
    public CategoryResponse update(UUID id, CategoryRequest request) {
        Category category = findCategoryOrThrow(id);
        String normalizedSlug = request.slug().trim().toLowerCase();

        if (!category.getSlug().equals(normalizedSlug) && categoryRepository.existsBySlug(normalizedSlug)) {
            throw new ConflictException("Category with slug '" + normalizedSlug + "' already exists");
        }

        categoryMapper.updateEntity(category, request);
        log.info("Updated category id={} slug={}", category.getId(), category.getSlug());
        return categoryMapper.toResponse(category);
    }

    @Override
    @Transactional
    public void deactivate(UUID id) {
        Category category = findCategoryOrThrow(id);
        category.setActive(false);
        log.info("Deactivated category id={}", id);
    }

    private Category findCategoryOrThrow(UUID id) {
        return categoryRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Category not found with id: " + id));
    }
}
