package com.jaskarn.orderflow.inventory;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
@Component
public class InventoryOutboxPublisher {
    private static final Logger log = LoggerFactory.getLogger(InventoryOutboxPublisher.class);
    private final InventoryOutboxRepository repository;
    private final KafkaTemplate<String, Object> kafkaTemplate;
    public InventoryOutboxPublisher(InventoryOutboxRepository repository, KafkaTemplate<String, Object> kafkaTemplate) {
        this.repository = repository; this.kafkaTemplate = kafkaTemplate;
    }
    @Scheduled(fixedDelayString = "${orderflow.outbox.delay:1000}")
    @Transactional
    public void publishPending() {
        for (var event : repository.findTop50ByPublishedAtIsNullOrderByCreatedAtAsc()) {
            try {
                kafkaTemplate.send("inventory.reservations", event.getOrderId().toString(), event.asMessage()).get();
                event.markPublished();
            } catch (Exception exception) {
                log.warn("Could not publish inventory outbox event for order {}; it will be retried", event.getOrderId(), exception);
                break;
            }
        }
    }
}
