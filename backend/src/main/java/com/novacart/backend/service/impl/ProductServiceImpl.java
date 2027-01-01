package com.novacart.backend.service.impl;

import com.novacart.backend.dto.common.PageResponse;
import com.novacart.backend.dto.product.ProductRequest;
import com.novacart.backend.dto.product.ProductResponse;
import com.novacart.backend.entity.Category;
import com.novacart.backend.entity.Product;
import com.novacart.backend.exception.ConflictException;
import com.novacart.backend.exception.ResourceNotFoundException;
import com.novacart.backend.mapper.ProductMapper;
import com.novacart.backend.repository.CategoryRepository;
import com.novacart.backend.repository.ProductRepository;
import com.novacart.backend.service.ProductService;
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
public class ProductServiceImpl implements ProductService {

    private final ProductRepository productRepository;
    private final CategoryRepository categoryRepository;
    private final ProductMapper productMapper;

    @Override
    @Transactional
    public ProductResponse create(ProductRequest request) {
        String normalizedSku = request.sku().trim().toUpperCase();
        String normalizedSlug = request.slug().trim().toLowerCase();

        if (productRepository.existsBySku(normalizedSku)) {
            throw new ConflictException("Product with SKU '" + normalizedSku + "' already exists");
        }
        if (productRepository.existsBySlug(normalizedSlug)) {
            throw new ConflictException("Product with slug '" + normalizedSlug + "' already exists");
        }

        Category category = findCategoryOrThrow(request.categoryId());
        Product saved = productRepository.save(productMapper.toEntity(request, category));
        log.info("Created product id={} sku={}", saved.getId(), saved.getSku());
        return productMapper.toResponse(saved);
    }

    @Override
    public ProductResponse getById(UUID id) {
        return productMapper.toResponse(findProductOrThrow(id));
    }

    @Override
    public ProductResponse getBySlug(String slug) {
        Product product = productRepository.findBySlug(slug.trim().toLowerCase())
                .orElseThrow(() -> new ResourceNotFoundException("Product not found for slug: " + slug));
        return productMapper.toResponse(product);
    }

    @Override
    public PageResponse<ProductResponse> getAllActive(Pageable pageable) {
        Page<ProductResponse> page = productRepository.findByActiveTrue(pageable)
                .map(productMapper::toResponse);
        return PageResponse.from(page);
    }

    @Override
    public PageResponse<ProductResponse> getByCategory(UUID categoryId, Pageable pageable) {
        findCategoryOrThrow(categoryId); // Ensure category exists instead of silently returning empty
        Page<ProductResponse> page = productRepository.findByCategoryIdAndActiveTrue(categoryId, pageable)
                .map(productMapper::toResponse);
        return PageResponse.from(page);
    }

    @Override
    @Transactional
    public ProductResponse update(UUID id, ProductRequest request) {
        Product product = findProductOrThrow(id);
        String normalizedSku = request.sku().trim().toUpperCase();
        String normalizedSlug = request.slug().trim().toLowerCase();

        if (!product.getSku().equals(normalizedSku) && productRepository.existsBySku(normalizedSku)) {
            throw new ConflictException("Product with SKU '" + normalizedSku + "' already exists");
        }
        if (!product.getSlug().equals(normalizedSlug) && productRepository.existsBySlug(normalizedSlug)) {
            throw new ConflictException("Product with slug '" + normalizedSlug + "' already exists");
        }

        Category category = findCategoryOrThrow(request.categoryId());
        productMapper.updateEntity(product, request, category);
        log.info("Updated product id={} sku={}", product.getId(), product.getSku());
        return productMapper.toResponse(product);
    }

    @Override
    @Transactional
    public void deactivate(UUID id) {
        Product product = findProductOrThrow(id);
        product.setActive(false);
        log.info("Deactivated product id={}", id);
    }

    private Product findProductOrThrow(UUID id) {
        return productRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Product not found with id: " + id));
    }

    private Category findCategoryOrThrow(UUID categoryId) {
        return categoryRepository.findById(categoryId)
                .orElseThrow(() -> new ResourceNotFoundException("Category not found with id: " + categoryId));
    }
}