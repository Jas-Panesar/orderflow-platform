package com.jaskarn.orderflow.orders;

import java.time.Instant;
import java.util.UUID;

public record OrderResponse(UUID id, String sku, int quantity, OrderStatus status, Instant createdAt) {
    public static OrderResponse from(OrderEntity order) {
        return new OrderResponse(order.getId(), order.getSku(), order.getQuantity(), order.getStatus(), order.getCreatedAt());
    }
}
