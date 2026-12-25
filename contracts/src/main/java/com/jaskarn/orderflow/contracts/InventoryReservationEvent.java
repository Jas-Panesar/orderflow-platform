package com.jaskarn.orderflow.contracts;

import java.time.Instant;
import java.util.UUID;

public record InventoryReservationEvent(
    UUID eventId,
    UUID sourceEventId,
    UUID orderId,
    String sku,
    int quantity,
    boolean reserved,
    String reason,
    Instant occurredAt
) {
}
