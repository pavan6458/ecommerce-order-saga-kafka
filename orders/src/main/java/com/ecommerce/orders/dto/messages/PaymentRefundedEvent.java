package com.ecommerce.orders.dto.messages;

import java.math.BigDecimal;
import java.time.Instant;
import java.util.UUID;

public record PaymentRefundedEvent(
        UUID sagaId,
        UUID orderId,
        String orderNumber,
        UUID paymentId,
        BigDecimal amount,
        String currency,
        Instant occurredAt
) {

}
