package com.hyesoh.orders_kafka.domain;

public enum OrderStatus {
    PENDING,
    PROCESSING,
    COMPLETED,
    FAILED,
    CANCELLING,
    CANCELLED
}
