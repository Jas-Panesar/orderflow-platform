package com.jaskarn.orderflow.inventory;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import java.time.Instant;
import java.util.UUID;
@Entity @Table(name = "processed_order_event")
public class ProcessedOrderEvent {
    @Id private UUID eventId;
    @Column(nullable = false) private Instant processedAt;
    protected ProcessedOrderEvent() { }
    public ProcessedOrderEvent(UUID eventId) { this.eventId = eventId; this.processedAt = Instant.now(); }
}
