package com.jaskarn.orderflow.notifications;
import com.jaskarn.orderflow.contracts.InventoryReservationEvent;
import org.springframework.kafka.annotation.KafkaListener;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;
@Component
public class NotificationListener {
    private final NotificationRepository repository;
    public NotificationListener(NotificationRepository repository) { this.repository = repository; }
    @KafkaListener(topics = "inventory.reservations", groupId = "notification-service")
    @Transactional
    public void record(InventoryReservationEvent event) {
        if (repository.existsBySourceEventId(event.eventId())) return;
        repository.save(new NotificationRecord(event));
    }
}
