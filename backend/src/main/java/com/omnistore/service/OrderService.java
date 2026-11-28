package com.omnistore.service;

import com.omnistore.config.CacheConfig;
import com.omnistore.dto.CreateOrderRequest;
import com.omnistore.dto.OrderDto;
import com.omnistore.model.Order;
import com.omnistore.model.OrderItem;
import com.omnistore.model.Product;
import com.omnistore.repository.OrderRepository;
import com.omnistore.repository.ProductRepository;
import org.springframework.cache.annotation.CacheEvict;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.*;

@Service
public class OrderService {

    private static final Set<String> VALID_STATUSES = Set.of(
            "PENDING", "CONFIRMED", "SHIPPING", "COMPLETED", "CANCELLED"
    );

    private final OrderRepository orderRepository;
    private final ProductRepository productRepository;

    public OrderService(OrderRepository orderRepository,
                        ProductRepository productRepository) {
        this.orderRepository = orderRepository;
        this.productRepository = productRepository;
    }

    @CacheEvict(value = {CacheConfig.CACHE_PRODUCTS, CacheConfig.CACHE_FACETS}, allEntries = true)
    @Transactional
    public OrderDto createOrder(CreateOrderRequest request) {
        Order order = new Order();
        order.setOrderCode(generateOrderCode());
        order.setCustomerName(request.customerName().trim());
        order.setCustomerPhone(request.customerPhone().trim());
        order.setShippingAddress(request.shippingAddress().trim());
        order.setNote(request.note() != null ? request.note().trim() : "");
        order.setStatus("PENDING");

        BigDecimal total = BigDecimal.ZERO;
        String currency = "VND";

        // Aggregate required quantities per productId to validate stock accurately
        Map<Long, Integer> totalRequestedByProduct = new LinkedHashMap<>();
        for (CreateOrderRequest.OrderItemRequest itemReq : request.items()) {
            totalRequestedByProduct.merge(itemReq.productId(), itemReq.quantity(), Integer::sum);
        }

        Map<Long, Product> loadedProducts = new HashMap<>();
        for (Map.Entry<Long, Integer> entry : totalRequestedByProduct.entrySet()) {
            Long productId = entry.getKey();
            int qtyNeeded = entry.getValue();
            Product product = productRepository.findById(productId)
                    .filter(p -> Boolean.TRUE.equals(p.getIsActive()))
                    .orElseThrow(() -> new NoSuchElementException("Sản phẩm không tồn tại hoặc đã ngừng bán (ID: " + productId + ")"));

            if (product.getStockQuantity() < qtyNeeded) {
                throw new IllegalArgumentException(
                        "Sản phẩm \"" + product.getName() + "\" chỉ còn " + product.getStockQuantity() + " sản phẩm trong kho");
            }
            loadedProducts.put(productId, product);
        }

        // Deduct stock and build order items
        for (CreateOrderRequest.OrderItemRequest itemReq : request.items()) {
            Product product = loadedProducts.get(itemReq.productId());
            product.setStockQuantity(product.getStockQuantity() - itemReq.quantity());

            OrderItem item = new OrderItem();
            item.setProductId(product.getId());
            item.setProductName(product.getName());
            item.setThumbnailUrl(product.getThumbnailUrl());
            item.setUnitPrice(product.getPrice());
            item.setQuantity(itemReq.quantity());
            item.setSelectedAttributes(itemReq.selectedAttributes());
            order.addItem(item);

            total = total.add(product.getPrice().multiply(BigDecimal.valueOf(itemReq.quantity())));
            if (product.getCurrency() != null && !product.getCurrency().isBlank()) {
                currency = product.getCurrency();
            }
        }

        productRepository.saveAll(loadedProducts.values());
        order.setTotalAmount(total);
        order.setCurrency(currency);

        Order saved = orderRepository.save(order);
        return toDto(saved);
    }

    @Transactional(readOnly = true)
    public List<OrderDto> listOrders(String status) {
        List<Order> orders;
        if (status != null && !status.isBlank() && !status.equalsIgnoreCase("ALL")) {
            orders = orderRepository.findByStatusOrderByCreatedAtDesc(status.trim().toUpperCase(Locale.ROOT));
        } else {
            orders = orderRepository.findAllByOrderByCreatedAtDesc();
        }
        return orders.stream().map(this::toDto).toList();
    }

    @CacheEvict(value = {CacheConfig.CACHE_PRODUCTS, CacheConfig.CACHE_FACETS}, allEntries = true)
    @Transactional
    public OrderDto updateOrderStatus(Long orderId, String newStatusRaw) {
        String newStatus = newStatusRaw == null ? "" : newStatusRaw.trim().toUpperCase(Locale.ROOT);
        if (!VALID_STATUSES.contains(newStatus)) {
            throw new IllegalArgumentException("Trạng thái không hợp lệ: " + newStatusRaw);
        }

        Order order = orderRepository.findById(orderId)
                .orElseThrow(() -> new NoSuchElementException("Không tìm thấy đơn hàng #" + orderId));

        String previousStatus = order.getStatus();
        // Restore stock if cancelling a non-cancelled order
        if (!"CANCELLED".equals(previousStatus) && "CANCELLED".equals(newStatus)) {
            for (OrderItem item : order.getItems()) {
                if (item.getProductId() != null) {
                    productRepository.findById(item.getProductId()).ifPresent(product -> {
                        product.setStockQuantity(product.getStockQuantity() + item.getQuantity());
                        productRepository.save(product);
                    });
                }
            }
        }

        order.setStatus(newStatus);
        Order saved = orderRepository.save(order);
        return toDto(saved);
    }

    private String generateOrderCode() {
        String datePart = LocalDate.now().format(DateTimeFormatter.BASIC_ISO_DATE);
        String randPart = UUID.randomUUID().toString().substring(0, 4).toUpperCase(Locale.ROOT);
        return "ORD-" + datePart + "-" + randPart;
    }

    private OrderDto toDto(Order order) {
        List<OrderDto.OrderItemDto> itemDtos = order.getItems().stream()
                .map(i -> new OrderDto.OrderItemDto(
                        i.getId(),
                        i.getProductId(),
                        i.getProductName(),
                        i.getThumbnailUrl(),
                        i.getUnitPrice(),
                        i.getQuantity(),
                        i.getSelectedAttributes()
                ))
                .toList();

        return new OrderDto(
                order.getId(),
                order.getOrderCode(),
                order.getCustomerName(),
                order.getCustomerPhone(),
                order.getShippingAddress(),
                order.getNote(),
                order.getStatus(),
                order.getTotalAmount(),
                order.getCurrency(),
                itemDtos,
                order.getCreatedAt(),
                order.getUpdatedAt()
        );
    }
}
