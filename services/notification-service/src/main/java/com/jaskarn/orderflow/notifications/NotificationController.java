package com.jaskarn.orderflow.notifications;

import java.time.Instant;
import java.util.List;
import java.util.UUID;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/notifications")
public class NotificationController {
    private final NotificationRepository repository;
    public NotificationController(NotificationRepository repository) { this.repository = repository; }
    @GetMapping
    public List<NotificationResponse> list() {
        return repository.findTop50ByOrderByCreatedAtDesc().stream().map(NotificationResponse::from).toList();
    }
    public record NotificationResponse(UUID id, UUID orderId, String outcome, String message, Instant createdAt) {
        static NotificationResponse from(NotificationRecord value) {
            return new NotificationResponse(value.getId(), value.getOrderId(), value.getOutcome(), value.getMessage(), value.getCreatedAt());
        }
    }
}
