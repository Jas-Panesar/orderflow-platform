package com.jaskarn.orderflow.inventory;

import com.jaskarn.orderflow.contracts.InventoryReservationEvent;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import java.time.Instant;
import java.util.UUID;

@Entity @Table(name = "inventory_outbox_event")
public class InventoryOutboxEvent {
    @Id private UUID id;
    @Column(name = "source_event_id", nullable = false, unique = true) private UUID sourceEventId;
    @Column(name = "order_id", nullable = false) private UUID orderId;
    @Column(nullable = false, length = 40) private String sku;
    @Column(nullable = false) private int quantity;
    @Column(nullable = false) private boolean reserved;
    @Column(nullable = false, length = 100) private String reason;
    @Column(name = "created_at", nullable = false) private Instant createdAt;
    @Column(name = "published_at") private Instant publishedAt;
    protected InventoryOutboxEvent() { }
    public InventoryOutboxEvent(UUID sourceEventId, UUID orderId, String sku, int quantity, boolean reserved, String reason) {
        id = UUID.randomUUID(); this.sourceEventId = sourceEventId; this.orderId = orderId; this.sku = sku;
        this.quantity = quantity; this.reserved = reserved; this.reason = reason; createdAt = Instant.now();
    }
    public InventoryReservationEvent asMessage() { return new InventoryReservationEvent(id, sourceEventId, orderId, sku, quantity, reserved, reason, createdAt); }
    public void markPublished() { publishedAt = Instant.now(); }
    public UUID getOrderId() { return orderId; }
}
