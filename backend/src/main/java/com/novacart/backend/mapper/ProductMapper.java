package com.novacart.backend.mapper;


import com.novacart.backend.dto.product.ProductRequest;
import com.novacart.backend.dto.product.ProductResponse;
import com.novacart.backend.entity.Category;
import com.novacart.backend.entity.Product;
import org.springframework.stereotype.Component;

@Component
public class ProductMapper {

    public Product toEntity(ProductRequest request, Category category) {
        Product product = new Product();
        product.setSku(request.sku().trim().toUpperCase());
        product.setName(request.name().trim());
        product.setSlug(request.slug().trim().toLowerCase());
        product.setDescription(request.description());
        product.setPrice(request.price());
        product.setStockQuantity(request.stockQuantity());
        product.setCategory(category);
        product.setActive(true);
        return product;
    }

    public void updateEntity(Product product, ProductRequest request, Category category) {
        product.setSku(request.sku().trim().toUpperCase());
        product.setName(request.name().trim());
        product.setSlug(request.slug().trim().toLowerCase());
        product.setDescription(request.description());
        product.setPrice(request.price());
        product.setStockQuantity(request.stockQuantity());
        product.setCategory(category);
    }

    public ProductResponse toResponse(Product product) {
        return new ProductResponse(
                product.getId(),
                product.getSku(),
                product.getName(),
                product.getSlug(),
                product.getDescription(),
                product.getPrice(),
                product.getStockQuantity(),
                product.isActive(),
                product.getCategory().getId(),
                product.getCategory().getName(),
                product.getCreatedAt(),
                product.getUpdatedAt()
        );
    }
}