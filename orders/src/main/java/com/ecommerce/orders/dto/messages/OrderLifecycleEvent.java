package com.ecommerce.orders.dto.messages;

import com.ecommerce.orders.entity.Order;
import com.ecommerce.orders.entity.ShippingAddress;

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

    public static OrderLifecycleEvent of(Order order, String eventType, String detail) {
        ShippingAddress address = order.getShippingAddress();

        return new OrderLifecycleEvent(
                order.getCorrelationId(),
                order.getId(),
                order.getOrderNumber(),
                order.getCustomerId(),
                eventType,
                order.getStatus().name(),
                address.recipientName(),
                address.phone(),
                order.getTotalAmount(),
                order.getCurrency(),
                detail,
                Instant.now()
        );
    }
}
