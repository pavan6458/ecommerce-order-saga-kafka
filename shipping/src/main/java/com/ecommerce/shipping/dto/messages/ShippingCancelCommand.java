package com.ecommerce.shipping.dto.messages;

import java.time.Instant;
import java.util.UUID;

public record ShippingCancelCommand(
        UUID sagaId,
        UUID orderId,
        String orderNumber,
        String reason,
        Instant occurredAt
) {
}
