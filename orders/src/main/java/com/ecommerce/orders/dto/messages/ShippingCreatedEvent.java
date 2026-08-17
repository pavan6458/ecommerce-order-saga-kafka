package com.ecommerce.orders.dto.messages;

import java.time.Instant;
import java.util.UUID;

public record ShippingCreatedEvent(
        UUID sagaId,
        UUID orderId,
        String orderNumber,
        UUID shipmentId,
        String carrier,
        String trackingId,
        Instant occurredAt
) {
}
