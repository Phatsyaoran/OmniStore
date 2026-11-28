package com.omnistore.dto;

import jakarta.validation.constraints.NotBlank;

public record UpdateOrderStatusRequest(
        @NotBlank(message = "Trạng thái đơn hàng không được để trống")
        String status
) {}
