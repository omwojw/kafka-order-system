package com.hyesoh.orders_kafka.dto;

import com.hyesoh.orders_kafka.domain.Inventory;

import java.math.BigDecimal;
import java.time.LocalDateTime;

public record InventoryResponse(Long id, String productId, Integer stock, BigDecimal unitPrice, LocalDateTime updatedAt) {
    public static InventoryResponse from(Inventory inventory) {
        return new InventoryResponse(
                inventory.getId(),
                inventory.getProductId(),
                inventory.getStock(),
                inventory.getUnitPrice(),
                inventory.getUpdatedAt()
        );
    }
}
