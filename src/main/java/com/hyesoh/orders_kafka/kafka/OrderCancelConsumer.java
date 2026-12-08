package com.hyesoh.orders_kafka.kafka;

import tools.jackson.databind.ObjectMapper;
import com.hyesoh.orders_kafka.config.KafkaConfig;
import com.hyesoh.orders_kafka.domain.Notification;
import com.hyesoh.orders_kafka.domain.OrderStatus;
import com.hyesoh.orders_kafka.dto.OrderCancelEvent;
import com.hyesoh.orders_kafka.repository.InventoryRepository;
import com.hyesoh.orders_kafka.repository.NotificationRepository;
import com.hyesoh.orders_kafka.repository.OrderRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.kafka.annotation.KafkaListener;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

@Slf4j
@Component
@RequiredArgsConstructor
public class OrderCancelConsumer {

    private final OrderRepository orderRepository;
    private final InventoryRepository inventoryRepository;
    private final NotificationRepository notificationRepository;
    private final ObjectMapper objectMapper;

    @Transactional
    @KafkaListener(topics = KafkaConfig.ORDER_CANCELLATIONS_TOPIC, groupId = "${spring.kafka.consumer.group-id}")
    public void consume(String payload) throws Exception {
        OrderCancelEvent event = objectMapper.readValue(payload, OrderCancelEvent.class);
        log.info("취소 이벤트 수신: orderId={}, restoreInventory={}", event.orderId(), event.restoreInventory());

        var order = orderRepository.findById(event.orderId())
                .orElseThrow(() -> new IllegalStateException("주문을 찾을 수 없습니다: " + event.orderId()));

        if (event.restoreInventory()) {
            inventoryRepository.findByProductId(event.productId()).ifPresent(inventory -> {
                inventory.setStock(inventory.getStock() + event.quantity());
                inventoryRepository.save(inventory);
                log.info("재고 복구: productId={}, 복구={}, 현재={}", event.productId(), event.quantity(), inventory.getStock());
            });
        }

        order.setStatus(OrderStatus.CANCELLED);
        orderRepository.save(order);

        notificationRepository.save(Notification.builder()
                .orderId(event.orderId())
                .phoneNumber(event.phoneNumber())
                .message(String.format("[주문취소] 주문 #%d (%s × %d개) 취소 완료", event.orderId(), event.productId(), event.quantity()))
                .build());

        log.info("취소 처리 완료: orderId={}", event.orderId());
    }
}
