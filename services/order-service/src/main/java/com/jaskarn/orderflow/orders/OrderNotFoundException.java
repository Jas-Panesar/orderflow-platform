package com.jaskarn.orderflow.orders;

import java.util.UUID;

public class OrderNotFoundException extends RuntimeException {
    public OrderNotFoundException(UUID id) {
        super("Order %s was not found".formatted(id));
    }
}
