package com.hyesoh.orders_kafka.dto;

import com.hyesoh.orders_kafka.domain.Notification;

import java.time.LocalDateTime;

public record NotificationResponse(
        Long id,
        Long orderId,
        String phoneNumber,
        String message,
        LocalDateTime sentAt
) {
    public static NotificationResponse from(Notification n) {
        return new NotificationResponse(n.getId(), n.getOrderId(), n.getPhoneNumber(), n.getMessage(), n.getSentAt());
    }
}
