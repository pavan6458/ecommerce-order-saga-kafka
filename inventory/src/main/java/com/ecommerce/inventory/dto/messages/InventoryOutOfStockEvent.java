package com.ecommerce.inventory.dto.messages;

import java.time.Instant;

public record InventoryOutOfStockEvent(
        String orderNumber,
        String productId,
        int requestedQuantity,
        String reason,
        Instant occurredAt
) {

    public static InventoryOutOfStockEvent from(OrderCreateEvent orderCreateEvent, String reason) {
        return new InventoryOutOfStockEvent(
                orderCreateEvent.orderId(),
                orderCreateEvent.productId(),
                orderCreateEvent.quantity(),
                reason,
                Instant.now()
        );
    }
}
