package com.ecommerce.notification.dto.messages;

import java.math.BigDecimal;
import java.time.Instant;
import java.util.UUID;

public record OrderLifecycleEvent(
        UUID sagaId,
        UUID orderId,
        String orderNumber,
        UUID customerId,
        String eventType,
        String status,
        String recipientName,
        String contactPhone,
        BigDecimal totalAmount,
        String currency,
        String detail,
        Instant occurredAt
) {
}
