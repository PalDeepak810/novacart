package com.novacart.backend.dto.product;

import java.math.BigDecimal;
import java.time.Instant;
import java.util.UUID;

public record ProductResponse(
        UUID id,
        String sku,
        String name,
        String slug,
        String description,
        BigDecimal price,
        Integer stockQuantity,
        boolean active,
        UUID categoryId,
        String categoryName,
        Instant createdAt,
        Instant updatedAt
) {
}
