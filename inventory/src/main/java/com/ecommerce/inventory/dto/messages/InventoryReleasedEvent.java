package com.ecommerce.inventory.dto.messages;

import java.time.Instant;
import java.util.UUID;

public record InventoryReleasedEvent(
        UUID sagaId,
        UUID orderId,
        String orderNumber,
        int releasedLineCount,
        Instant occurredAt
) {

    public static InventoryReleasedEvent from(InventoryReleaseCommand command) {
        return new InventoryReleasedEvent(
                command.sagaId(),
                command.orderId(),
                command.orderNumber(),
                command.lines().size(),
                Instant.now()
        );
    }
}
