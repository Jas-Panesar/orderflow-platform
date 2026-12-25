package com.jaskarn.orderflow.orders;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import java.time.Instant;
import java.util.UUID;

@Entity
@Table(name = "customer_order")
public class OrderEntity {
    @Id
    private UUID id;

    @Column(nullable = false, length = 40)
    private String sku;

    @Column(nullable = false)
    private int quantity;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 20)
    private OrderStatus status;

    @Column(name = "created_at", nullable = false)
    private Instant createdAt;

    protected OrderEntity() {
    }

    public OrderEntity(String sku, int quantity) {
        this.id = UUID.randomUUID();
        this.sku = sku;
        this.quantity = quantity;
        this.status = OrderStatus.PROCESSING;
        this.createdAt = Instant.now();
    }

    public void applyReservation(boolean reserved) {
        this.status = reserved ? OrderStatus.CONFIRMED : OrderStatus.REJECTED;
    }

    public UUID getId() { return id; }
    public String getSku() { return sku; }
    public int getQuantity() { return quantity; }
    public OrderStatus getStatus() { return status; }
    public Instant getCreatedAt() { return createdAt; }
}
