package com.ecommerce.orders.dto.messages;

import java.time.Instant;
import java.util.UUID;

public record InventoryReleasedEvent(
        UUID sagaId,
        UUID orderId,
        String orderNumber,
        int releasedLineCount,
        Instant occurredAt
) {
}
