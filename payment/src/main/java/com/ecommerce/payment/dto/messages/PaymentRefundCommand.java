package com.ecommerce.payment.dto.messages;

import java.time.Instant;
import java.util.UUID;

public record PaymentRefundCommand(
        UUID sagaId,
        UUID orderId,
        String orderNumber,
        UUID paymentId,
        String reason,
        Instant occurredAt
) {
}
