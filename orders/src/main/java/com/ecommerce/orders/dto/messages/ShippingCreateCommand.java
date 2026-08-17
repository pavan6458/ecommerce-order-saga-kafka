package com.ecommerce.orders.dto.messages;

import com.ecommerce.orders.entity.Order;
import com.ecommerce.orders.entity.ShippingAddress;

import java.time.Instant;
import java.util.UUID;

public record ShippingCreateCommand(
        UUID sagaId,
        UUID orderId,
        String orderNumber,
        String recipientName,
        String city,
        String postalCode,
        String countryCode,
        Instant occurredAt
) {

    public static ShippingCreateCommand from(Order order) {
        ShippingAddress address = order.getShippingAddress();

        return new ShippingCreateCommand(
                order.getCorrelationId(),
                order.getId(),
                order.getOrderNumber(),
                address.recipientName(),
                address.city(),
                address.postalCode(),
                address.countryCode(),
                Instant.now()
        );
    }
}
