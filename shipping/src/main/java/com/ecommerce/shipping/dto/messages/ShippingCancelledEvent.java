package com.ecommerce.shipping.dto.messages;

import java.time.Instant;
import java.util.UUID;

public record ShippingCancelledEvent(
        UUID sagaId,
        UUID orderId,
        String orderNumber,
        String trackingId,
        Instant occurredAt
) {

    public static ShippingCancelledEvent from(ShippingCancelCommand command, String trackingId) {
        return new ShippingCancelledEvent(
                command.sagaId(),
                command.orderId(),
                command.orderNumber(),
                trackingId,
                Instant.now()
        );
    }
}
