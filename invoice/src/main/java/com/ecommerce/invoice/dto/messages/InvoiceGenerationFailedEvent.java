package com.ecommerce.invoice.dto.messages;

import java.time.Instant;
import java.util.UUID;

public record InvoiceGenerationFailedEvent(
        UUID sagaId,
        UUID orderId,
        String orderNumber,
        String reason,
        Instant occurredAt
) {

    public static InvoiceGenerationFailedEvent from(InvoiceGenerateCommand command, String reason) {
        return new InvoiceGenerationFailedEvent(
                command.sagaId(),
                command.orderId(),
                command.orderNumber(),
                reason,
                Instant.now()
        );
    }
}
