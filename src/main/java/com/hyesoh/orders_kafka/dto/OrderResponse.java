package com.hyesoh.orders_kafka.dto;

import com.hyesoh.orders_kafka.domain.Order;
import com.hyesoh.orders_kafka.domain.OrderStatus;

import java.math.BigDecimal;
import java.time.LocalDateTime;

public record OrderResponse(
        Long id,
        String customerId,
        String productId,
        Integer quantity,
        BigDecimal totalPrice,
        String phoneNumber,
        OrderStatus status,
        LocalDateTime createdAt
) {
    public static OrderResponse from(Order order) {
        return new OrderResponse(
                order.getId(),
                order.getCustomerId(),
                order.getProductId(),
                order.getQuantity(),
                order.getTotalPrice(),
                order.getPhoneNumber(),
                order.getStatus(),
                order.getCreatedAt()
        );
    }
}
