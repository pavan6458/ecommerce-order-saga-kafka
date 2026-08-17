package com.ecommerce.inventory.dto.messages;

import java.time.Instant;
import java.util.UUID;

public record InventoryReservedEvent(
        String orderNumber,
        String productId,
        int quantity,
        UUID offerId,
        Instant occurredAt
) {

    public static InventoryReservedEvent from(OrderCreateEvent orderCreateEvent, UUID offerId) {
        return new InventoryReservedEvent(
                orderCreateEvent.orderId(),
                orderCreateEvent.productId(),
                orderCreateEvent.quantity(),
                offerId,
                Instant.now()
        );
    }
}
