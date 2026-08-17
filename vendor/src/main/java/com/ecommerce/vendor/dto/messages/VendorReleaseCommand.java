package com.ecommerce.vendor.dto.messages;

import java.time.Instant;
import java.util.List;
import java.util.UUID;

public record VendorReleaseCommand(
        UUID sagaId,
        UUID orderId,
        String orderNumber,
        String reason,
        List<UUID> offerIds,
        Instant occurredAt
) {
}
