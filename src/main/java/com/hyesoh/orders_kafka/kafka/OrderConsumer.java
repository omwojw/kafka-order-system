package com.hyesoh.orders_kafka.kafka;

import tools.jackson.databind.ObjectMapper;
import com.hyesoh.orders_kafka.config.KafkaConfig;
import com.hyesoh.orders_kafka.domain.Notification;
import com.hyesoh.orders_kafka.domain.OrderStatus;
import com.hyesoh.orders_kafka.dto.OrderEvent;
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
public class OrderConsumer {

    private final OrderRepository orderRepository;
    private final InventoryRepository inventoryRepository;
    private final NotificationRepository notificationRepository;
    private final ObjectMapper objectMapper;

    @Transactional
    @KafkaListener(topics = KafkaConfig.ORDERS_TOPIC, groupId = "${spring.kafka.consumer.group-id}")
    public void consume(String payload) throws Exception {
        OrderEvent event = objectMapper.readValue(payload, OrderEvent.class);
        log.info("주문 이벤트 수신: orderId={}, productId={}, quantity={}",
                event.orderId(), event.productId(), event.quantity());

        var order = orderRepository.findById(event.orderId())
                .orElseThrow(() -> new IllegalStateException("주문을 찾을 수 없습니다: " + event.orderId()));

        var inventoryOpt = inventoryRepository.findByProductId(event.productId());
        String notificationMessage;

        if (inventoryOpt.isEmpty()) {
            order.setStatus(OrderStatus.FAILED);
            notificationMessage = String.format("[주문취소] 주문 #%d (%s) — 등록된 재고가 없어 취소되었습니다.",
                    event.orderId(), event.productId());
            log.warn("재고 정보 없음: productId={}", event.productId());
        } else {
            var inventory = inventoryOpt.get();
            if (inventory.getStock() < event.quantity()) {
                order.setStatus(OrderStatus.FAILED);
                notificationMessage = String.format("[주문취소] 주문 #%d (%s × %d개) — 재고 부족 (현재 재고: %d개)",
                        event.orderId(), event.productId(), event.quantity(), inventory.getStock());
                log.warn("재고 부족: productId={}, 요청={}, 현재재고={}",
                        event.productId(), event.quantity(), inventory.getStock());
            } else {
                inventory.setStock(inventory.getStock() - event.quantity());
                inventoryRepository.save(inventory);
                order.setStatus(OrderStatus.COMPLETED);
                notificationMessage = String.format("[주문완료] 주문 #%d (%s × %d개, 총 %,d원) — 처리 완료",
                        event.orderId(), event.productId(), event.quantity(), order.getTotalPrice().longValue());
                log.info("재고 차감: productId={}, 차감={}, 잔여={}", event.productId(), event.quantity(), inventory.getStock());
            }
        }

        orderRepository.save(order);
        notificationRepository.save(Notification.builder()
                .orderId(event.orderId())
                .phoneNumber(event.phoneNumber())
                .message(notificationMessage)
                .build());
        log.info("알림 저장: phone={}", event.phoneNumber());
    }
}
