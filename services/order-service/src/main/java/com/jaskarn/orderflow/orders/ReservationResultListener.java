package com.jaskarn.orderflow.orders;

import com.jaskarn.orderflow.contracts.InventoryReservationEvent;
import org.springframework.kafka.annotation.KafkaListener;
import org.springframework.stereotype.Component;

@Component
public class ReservationResultListener {
    private final OrderService orderService;
    public ReservationResultListener(OrderService orderService) { this.orderService = orderService; }
    @KafkaListener(topics = "inventory.reservations", groupId = "order-service")
    public void onReservation(InventoryReservationEvent event) { orderService.applyReservation(event); }
}
