package com.ecommerce.orders.dto.messages;

import java.time.Instant;
import java.util.UUID;

public record ShippingCreationFailedEvent(
        UUID sagaId,
        UUID orderId,
        String orderNumber,
        String reason,
        Instant occurredAt
) {
}
