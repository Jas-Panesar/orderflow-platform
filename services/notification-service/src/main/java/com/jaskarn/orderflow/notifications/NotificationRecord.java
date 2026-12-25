package com.jaskarn.orderflow.notifications;
import com.jaskarn.orderflow.contracts.InventoryReservationEvent;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import java.time.Instant;
import java.util.UUID;
@Entity @Table(name = "notification_record")
public class NotificationRecord {
    @Id private UUID id;
    @Column(name = "source_event_id", nullable = false, unique = true) private UUID sourceEventId;
    @Column(name = "order_id", nullable = false) private UUID orderId;
    @Column(nullable = false, length = 20) private String outcome;
    @Column(nullable = false, length = 200) private String message;
    @Column(name = "created_at", nullable = false) private Instant createdAt;
    protected NotificationRecord() { }
    public NotificationRecord(InventoryReservationEvent event) {
        id = UUID.randomUUID(); sourceEventId = event.eventId(); orderId = event.orderId();
        outcome = event.reserved() ? "CONFIRMED" : "REJECTED"; message = "Order " + event.orderId() + ": " + event.reason(); createdAt = Instant.now();
    }
    public UUID getId() { return id; }
    public UUID getOrderId() { return orderId; }
    public String getOutcome() { return outcome; }
    public String getMessage() { return message; }
    public Instant getCreatedAt() { return createdAt; }
}
