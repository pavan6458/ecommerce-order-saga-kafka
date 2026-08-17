package com.ecommerce.inventory.dto.messages;

import java.time.Instant;
import java.util.List;
import java.util.UUID;

public record InventoryReleaseCommand(
        UUID sagaId,
        UUID orderId,
        String orderNumber,
        String reason,
        List<ReleaseLine> lines,
        Instant occurredAt
) {

    public record ReleaseLine(String productId, UUID offerId, int quantity) {
    }
}
