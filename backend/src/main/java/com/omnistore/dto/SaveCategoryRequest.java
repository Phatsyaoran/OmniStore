package com.omnistore.dto;

import com.omnistore.model.CategoryAttributeField;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

import java.util.List;

public record SaveCategoryRequest(
        @NotBlank(message = "Tên danh mục không được để trống")
        @Size(max = 120)
        String name,

        @Size(max = 140)
        String slug,

        String description,

        @Size(max = 64)
        String icon,

        Integer displayOrder,

        List<CategoryAttributeField> attributeSchema,

        Boolean isActive
) {}
