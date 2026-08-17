package com.ecommerce.orders.dto.messages;

import java.math.BigDecimal;
import java.time.Instant;
import java.util.UUID;

public record InvoiceGeneratedEvent(
        UUID sagaId,
        UUID orderId,
        String orderNumber,
        UUID invoiceId,
        String invoiceNumber,
        BigDecimal taxAmount,
        BigDecimal totalAmount,
        String currency,
        Instant occurredAt
) {
}
