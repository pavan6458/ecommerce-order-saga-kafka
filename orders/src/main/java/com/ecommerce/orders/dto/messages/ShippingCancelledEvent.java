package com.ecommerce.orders.dto.messages;

import java.time.Instant;
import java.util.UUID;

public record ShippingCancelledEvent(
        UUID sagaId,
        UUID orderId,
        String orderNumber,
        String trackingId,
        Instant occurredAt
) {
}
