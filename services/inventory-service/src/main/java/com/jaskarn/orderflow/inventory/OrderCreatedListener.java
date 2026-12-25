package com.jaskarn.orderflow.inventory;
import com.jaskarn.orderflow.contracts.OrderCreatedEvent;
import org.springframework.kafka.annotation.KafkaListener;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;
@Component
public class OrderCreatedListener {
    private final StockRepository stockRepository;
    private final ProcessedEventRepository processedEvents;
    private final InventoryOutboxRepository outboxRepository;
    public OrderCreatedListener(StockRepository stockRepository, ProcessedEventRepository processedEvents, InventoryOutboxRepository outboxRepository) {
        this.stockRepository = stockRepository; this.processedEvents = processedEvents; this.outboxRepository = outboxRepository;
    }
    @KafkaListener(topics = "orders.created", groupId = "inventory-service")
    @Transactional
    public void reserve(OrderCreatedEvent event) {
        if (processedEvents.existsById(event.eventId())) return;
        var item = stockRepository.findForReservation(event.sku()).orElse(null);
        boolean reserved = item != null && item.reserve(event.quantity());
        processedEvents.save(new ProcessedOrderEvent(event.eventId()));
        String reason = reserved ? "Stock reserved" : item == null ? "Unknown SKU" : "Insufficient stock";
        outboxRepository.save(new InventoryOutboxEvent(event.eventId(), event.orderId(), event.sku(), event.quantity(), reserved, reason));
    }
}
