package com.ecommerce.orders.dto.messages;

import java.time.Instant;

public record InventoryOutOfStockEvent(
        String orderNumber,
        String productId,
        int requestedQuantity,
        String reason,
        Instant occurredAt
) {
}
