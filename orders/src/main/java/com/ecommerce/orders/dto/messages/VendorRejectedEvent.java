package com.ecommerce.orders.dto.messages;

import java.time.Instant;
import java.util.UUID;

public record VendorRejectedEvent(
        UUID sagaId,
        UUID orderId,
        String orderNumber,
        UUID rejectedOfferId,
        String reason,
        Instant occurredAt
) {
}
