package com.hyesoh.orders_kafka.dto;

public record OrderCancelEvent(
        Long orderId,
        String productId,
        Integer quantity,
        String phoneNumber,
        boolean restoreInventory
) {}
