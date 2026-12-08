package com.hyesoh.orders_kafka.dto;

import java.math.BigDecimal;

public record OrderEvent(
        Long orderId,
        String customerId,
        String productId,
        Integer quantity,
        BigDecimal totalPrice,
        String phoneNumber
) {}
