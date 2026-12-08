package com.hyesoh.orders_kafka.service;

import com.hyesoh.orders_kafka.domain.Inventory;
import com.hyesoh.orders_kafka.dto.InventoryRequest;
import com.hyesoh.orders_kafka.dto.InventoryResponse;
import com.hyesoh.orders_kafka.repository.InventoryRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
@RequiredArgsConstructor
public class InventoryService {

    private final InventoryRepository inventoryRepository;

    @Transactional
    public InventoryResponse addStock(InventoryRequest request) {
        Inventory inventory = inventoryRepository.findByProductId(request.productId())
                .orElse(Inventory.builder().productId(request.productId()).stock(0).build());
        inventory.setStock(inventory.getStock() + request.stock());
        inventory.setUnitPrice(request.unitPrice());
        return InventoryResponse.from(inventoryRepository.save(inventory));
    }

    @Transactional(readOnly = true)
    public List<InventoryResponse> getAllInventory() {
        return inventoryRepository.findAll().stream()
                .map(InventoryResponse::from)
                .toList();
    }
}
