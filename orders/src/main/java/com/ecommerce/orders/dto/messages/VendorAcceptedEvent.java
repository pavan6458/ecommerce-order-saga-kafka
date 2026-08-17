package com.ecommerce.orders.dto.messages;

import java.time.Instant;
import java.util.List;
import java.util.UUID;

public record VendorAcceptedEvent(
        UUID sagaId,
        UUID orderId,
        String orderNumber,
        List<AcceptedLine> acceptances,
        Instant occurredAt
) {

    public record AcceptedLine(UUID offerId, UUID vendorId, String vendorCode, int slaMinutes) {
    }
}
