package com.jaskarn.orderflow.orders;

import com.jaskarn.orderflow.contracts.OrderCreatedEvent;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

@Component
public class OutboxPublisher {
    private static final Logger log = LoggerFactory.getLogger(OutboxPublisher.class);
    private final OutboxRepository outboxRepository;
    private final KafkaTemplate<String, Object> kafkaTemplate;
    public OutboxPublisher(OutboxRepository outboxRepository, KafkaTemplate<String, Object> kafkaTemplate) {
        this.outboxRepository = outboxRepository; this.kafkaTemplate = kafkaTemplate;
    }
    @Scheduled(fixedDelayString = "${orderflow.outbox.delay:1000}")
    @Transactional
    public void publishPending() {
        for (OutboxEvent event : outboxRepository.findTop50ByPublishedAtIsNullOrderByCreatedAtAsc()) {
            var message = new OrderCreatedEvent(event.getId(), event.getOrderId(), event.getSku(), event.getQuantity(), event.getCreatedAt());
            try {
                kafkaTemplate.send("orders.created", event.getOrderId().toString(), message).get();
                event.markPublished();
            } catch (Exception exception) {
                log.warn("Could not publish order outbox event {}; it will be retried", event.getId(), exception);
                break;
            }
        }
    }
}
