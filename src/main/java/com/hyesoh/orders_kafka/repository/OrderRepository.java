package com.hyesoh.orders_kafka.repository;

import com.hyesoh.orders_kafka.domain.Order;
import org.springframework.data.jpa.repository.JpaRepository;

public interface OrderRepository extends JpaRepository<Order, Long> {
}
