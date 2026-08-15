package com.ecommerce.orders.domain;

import java.util.UUID;

/** Raised when a lookup by id, order number, or correlation id has no matching {@code Order}. */
public class OrderNotFoundException extends RuntimeException {

    public OrderNotFoundException(UUID id) {
        super("Order not found: " + id);
    }

    public OrderNotFoundException(String message) {
        super(message);
    }
}
