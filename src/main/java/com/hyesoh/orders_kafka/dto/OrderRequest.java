package com.hyesoh.orders_kafka.dto;

public record OrderRequest(
        String customerId,
        String productId,
        Integer quantity,
        String phoneNumber
) {}
