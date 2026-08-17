package com.ecommerce.orders.dto.messages;

import com.ecommerce.orders.entity.Order;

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

    public static PaymentRefundCommand from(Order order, String reason) {
        return new PaymentRefundCommand(
                order.getCorrelationId(),
                order.getId(),
                order.getOrderNumber(),
                order.getPaymentId(),
                reason,
                Instant.now()
        );
    }
}
