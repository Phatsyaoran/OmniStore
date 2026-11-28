package com.omnistore.dto;

import jakarta.validation.Valid;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

import java.util.List;
import java.util.Map;

public record CreateOrderRequest(
        @NotBlank(message = "Vui lòng nhập họ tên người nhận")
        @Size(max = 160)
        String customerName,

        @NotBlank(message = "Vui lòng nhập số điện thoại")
        @Size(max = 40)
        String customerPhone,

        @NotBlank(message = "Vui lòng nhập địa chỉ giao hàng")
        String shippingAddress,

        String note,

        @NotEmpty(message = "Giỏ hàng đang trống")
        @Valid
        List<OrderItemRequest> items
) {
    public record OrderItemRequest(
            @NotNull(message = "Thiếu mã sản phẩm")
            Long productId,

            @NotNull(message = "Thiếu số lượng")
            @Min(value = 1, message = "Số lượng tối thiểu là 1")
            Integer quantity,

            Map<String, String> selectedAttributes
    ) {}
}
