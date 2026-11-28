package com.omnistore.dto;

import java.math.BigDecimal;
import java.util.List;
import java.util.Map;

public record ProductDto(
        Long id,
        Long categoryId,
        String categoryName,
        String categorySlug,
        String name,
        String slug,
        String description,
        BigDecimal price,
        BigDecimal originalPrice,
        String currency,
        String thumbnailUrl,
        List<String> gallery,
        Map<String, Object> attributes,
        Integer stockQuantity,
        Boolean isFeatured
) {}
