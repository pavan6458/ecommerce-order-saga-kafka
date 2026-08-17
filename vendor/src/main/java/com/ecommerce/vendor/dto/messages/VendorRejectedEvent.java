package com.ecommerce.vendor.dto.messages;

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

    public static VendorRejectedEvent from(VendorAcceptCommand command, UUID rejectedOfferId, String reason) {
        return new VendorRejectedEvent(
                command.sagaId(),
                command.orderId(),
                command.orderNumber(),
                rejectedOfferId,
                reason,
                Instant.now()
        );
    }
}
