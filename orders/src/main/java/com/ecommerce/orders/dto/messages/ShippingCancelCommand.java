package com.ecommerce.orders.dto.messages;

import com.ecommerce.orders.entity.Order;

import java.time.Instant;
import java.util.UUID;

public record ShippingCancelCommand(
        UUID sagaId,
        UUID orderId,
        String orderNumber,
        String reason,
        Instant occurredAt
) {

    public static ShippingCancelCommand from(Order order, String reason) {
        return new ShippingCancelCommand(
                order.getCorrelationId(),
                order.getId(),
                order.getOrderNumber(),
                reason,
                Instant.now()
        );
    }
}
