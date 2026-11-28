package com.omnistore.dto;

import com.omnistore.model.CategoryAttributeField;

import java.util.List;

public record CategoryDto(
        Long id,
        String name,
        String slug,
        String description,
        String icon,
        Integer displayOrder,
        List<CategoryAttributeField> attributeSchema,
        Boolean isActive,
        long productCount
) {}
