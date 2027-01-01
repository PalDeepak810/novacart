package com.novacart.backend.dto.category;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

public record CategoryRequest(
        @NotBlank(message = "Category is required")
        @Size(max = 100, message = "Category name must be at most 100 character")
        String name,

        @NotBlank(message = "Category slug is required")
        @Size(max = 120, message = "Category slug must be at most 120 characters")
                String slug,

        String description
) {
}
