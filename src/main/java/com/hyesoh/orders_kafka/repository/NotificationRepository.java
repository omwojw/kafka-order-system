package com.hyesoh.orders_kafka.repository;

import com.hyesoh.orders_kafka.domain.Notification;
import org.springframework.data.jpa.repository.JpaRepository;

public interface NotificationRepository extends JpaRepository<Notification, Long> {
}
