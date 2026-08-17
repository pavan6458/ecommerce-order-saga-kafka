package com.ecommerce.shipping.dto.messages;

import java.time.Instant;
import java.util.UUID;

public record ShippingCreateCommand(
        UUID sagaId,
        UUID orderId,
        String orderNumber,
        String recipientName,
        String city,
        String postalCode,
        String countryCode,
        Instant occurredAt
) {
}
