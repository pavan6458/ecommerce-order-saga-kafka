package com.ecommerce.orders.dto.messages;

import java.time.Instant;
import java.util.UUID;

public record InventoryReservedEvent(
        String orderNumber,
        String productId,
        int quantity,
        UUID offerId,
        Instant occurredAt
) {
}
