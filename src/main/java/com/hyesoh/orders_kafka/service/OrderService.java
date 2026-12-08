package com.hyesoh.orders_kafka.service;

import com.hyesoh.orders_kafka.config.KafkaConfig;
import com.hyesoh.orders_kafka.domain.Order;
import com.hyesoh.orders_kafka.domain.OrderStatus;
import com.hyesoh.orders_kafka.dto.OrderCancelEvent;
import com.hyesoh.orders_kafka.dto.OrderEvent;
import com.hyesoh.orders_kafka.dto.OrderRequest;
import com.hyesoh.orders_kafka.dto.OrderResponse;
import com.hyesoh.orders_kafka.kafka.EventPublisher;
import com.hyesoh.orders_kafka.repository.InventoryRepository;
import com.hyesoh.orders_kafka.repository.OrderRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.util.List;
import java.util.Set;

@Service
@RequiredArgsConstructor
public class OrderService {

    private static final Set<OrderStatus> CANCELLABLE = Set.of(OrderStatus.PENDING, OrderStatus.COMPLETED);

    private final OrderRepository orderRepository;
    private final InventoryRepository inventoryRepository;
    private final EventPublisher eventPublisher;

    @Transactional
    public OrderResponse createOrder(OrderRequest request) {
        BigDecimal unitPrice = inventoryRepository.findByProductId(request.productId())
                .orElseThrow(() -> new IllegalArgumentException("등록된 재고가 없습니다: " + request.productId()))
                .getUnitPrice();
        BigDecimal totalPrice = unitPrice.multiply(BigDecimal.valueOf(request.quantity()));

        Order order = Order.builder()
                .customerId(request.customerId())
                .productId(request.productId())
                .quantity(request.quantity())
                .totalPrice(totalPrice)
                .phoneNumber(request.phoneNumber())
                .status(OrderStatus.PENDING)
                .build();

        Order saved = orderRepository.save(order);

        eventPublisher.publish(
                KafkaConfig.ORDERS_TOPIC,
                String.valueOf(saved.getId()),
                new OrderEvent(saved.getId(), saved.getCustomerId(), saved.getProductId(),
                        saved.getQuantity(), saved.getTotalPrice(), saved.getPhoneNumber())
        );

        return OrderResponse.from(saved);
    }

    @Transactional
    public OrderResponse cancelOrder(Long id) {
        Order order = orderRepository.findById(id)
                .orElseThrow(() -> new IllegalArgumentException("주문을 찾을 수 없습니다: " + id));

        if (!CANCELLABLE.contains(order.getStatus())) {
            throw new IllegalStateException("취소할 수 없는 상태입니다: " + order.getStatus());
        }

        boolean restoreInventory = order.getStatus() == OrderStatus.COMPLETED;
        order.setStatus(OrderStatus.CANCELLING);
        orderRepository.save(order);

        eventPublisher.publish(
                KafkaConfig.ORDER_CANCELLATIONS_TOPIC,
                String.valueOf(order.getId()),
                new OrderCancelEvent(order.getId(), order.getProductId(), order.getQuantity(),
                        order.getPhoneNumber(), restoreInventory)
        );

        return OrderResponse.from(order);
    }

    @Transactional(readOnly = true)
    public OrderResponse getOrder(Long id) {
        Order order = orderRepository.findById(id)
                .orElseThrow(() -> new IllegalArgumentException("Order not found: " + id));
        return OrderResponse.from(order);
    }

    @Transactional(readOnly = true)
    public List<OrderResponse> getAllOrders() {
        return orderRepository.findAll().stream()
                .map(OrderResponse::from)
                .toList();
    }
}
