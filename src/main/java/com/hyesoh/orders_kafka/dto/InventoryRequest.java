package com.hyesoh.orders_kafka.dto;

import java.math.BigDecimal;

public record InventoryRequest(String productId, Integer stock, BigDecimal unitPrice) {}
