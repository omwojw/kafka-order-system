package com.hyesoh.orders_kafka.controller;

import com.hyesoh.orders_kafka.dto.InventoryRequest;
import com.hyesoh.orders_kafka.dto.InventoryResponse;
import com.hyesoh.orders_kafka.service.InventoryService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/inventory")
@RequiredArgsConstructor
public class InventoryController {

    private final InventoryService inventoryService;

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public InventoryResponse addStock(@RequestBody InventoryRequest request) {
        return inventoryService.addStock(request);
    }

    @GetMapping
    public List<InventoryResponse> getAllInventory() {
        return inventoryService.getAllInventory();
    }
}
