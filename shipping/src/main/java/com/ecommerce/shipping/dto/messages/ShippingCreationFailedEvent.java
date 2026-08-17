package com.ecommerce.shipping.dto.messages;

import java.time.Instant;
import java.util.UUID;

public record ShippingCreationFailedEvent(
        UUID sagaId,
        UUID orderId,
        String orderNumber,
        String reason,
        Instant occurredAt
) {

    public static ShippingCreationFailedEvent from(ShippingCreateCommand command, String reason) {
        return new ShippingCreationFailedEvent(
                command.sagaId(),
                command.orderId(),
                command.orderNumber(),
                reason,
                Instant.now()
        );
    }
}
