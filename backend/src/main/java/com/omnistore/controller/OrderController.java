package com.omnistore.controller;

import com.omnistore.dto.CreateOrderRequest;
import com.omnistore.dto.OrderDto;
import com.omnistore.dto.UpdateOrderStatusRequest;
import com.omnistore.service.OrderService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
public class OrderController {

    private final OrderService orderService;

    public OrderController(OrderService orderService) {
        this.orderService = orderService;
    }

    // Public customer checkout endpoint
    @PostMapping("/api/orders")
    @ResponseStatus(HttpStatus.CREATED)
    public OrderDto createOrder(@Valid @RequestBody CreateOrderRequest request) {
        return orderService.createOrder(request);
    }

    // Protected admin endpoints
    @GetMapping("/api/admin/orders")
    public List<OrderDto> listOrders(@RequestParam(required = false) String status) {
        return orderService.listOrders(status);
    }

    @PatchMapping("/api/admin/orders/{id}/status")
    public OrderDto updateOrderStatus(@PathVariable Long id,
                                      @Valid @RequestBody UpdateOrderStatusRequest request) {
        return orderService.updateOrderStatus(id, request.status());
    }
}
