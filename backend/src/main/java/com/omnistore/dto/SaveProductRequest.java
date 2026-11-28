package com.omnistore.dto;

import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

import java.math.BigDecimal;
import java.util.List;
import java.util.Map;

public record SaveProductRequest(
        @NotNull(message = "Vui lòng chọn danh mục")
        Long categoryId,

        @NotBlank(message = "Tên sản phẩm không được để trống")
        @Size(max = 200)
        String name,

        @Size(max = 220)
        String slug,

        String description,

        @NotNull(message = "Giá bán không được để trống")
        @DecimalMin(value = "0", message = "Giá bán phải >= 0")
        BigDecimal price,

        @DecimalMin(value = "0", message = "Giá gốc phải >= 0")
        BigDecimal originalPrice,

        String currency,

        String thumbnailUrl,

        List<String> gallery,

        Map<String, Object> attributes,

        @NotNull(message = "Tồn kho không được để trống")
        @Min(value = 0, message = "Tồn kho phải >= 0")
        Integer stockQuantity,

        Boolean isFeatured,

        Boolean isActive
) {}
