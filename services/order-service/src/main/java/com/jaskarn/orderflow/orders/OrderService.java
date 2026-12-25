package com.jaskarn.orderflow.orders;

import com.jaskarn.orderflow.contracts.InventoryReservationEvent;
import java.util.List;
import java.util.UUID;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class OrderService {
    private final OrderRepository orderRepository;
    private final OutboxRepository outboxRepository;

    public OrderService(OrderRepository orderRepository, OutboxRepository outboxRepository) {
        this.orderRepository = orderRepository;
        this.outboxRepository = outboxRepository;
    }

    @Transactional
    public OrderResponse placeOrder(CreateOrderRequest request) {
        OrderEntity order = orderRepository.save(new OrderEntity(request.sku(), request.quantity()));
        outboxRepository.save(new OutboxEvent(order.getId(), order.getSku(), order.getQuantity()));
        return OrderResponse.from(order);
    }

    @Transactional(readOnly = true)
    public OrderResponse getOrder(UUID id) {
        return orderRepository.findById(id).map(OrderResponse::from)
            .orElseThrow(() -> new OrderNotFoundException(id));
    }

    @Transactional(readOnly = true)
    public List<OrderResponse> listOrders() {
        return orderRepository.findTop50ByOrderByCreatedAtDesc().stream().map(OrderResponse::from).toList();
    }

    @Transactional
    public void applyReservation(InventoryReservationEvent event) {
        orderRepository.findById(event.orderId()).ifPresent(order -> {
            if (order.getStatus() == OrderStatus.PROCESSING) order.applyReservation(event.reserved());
        });
    }
}
