package com.ecommerce.orders.dto.messages;

import com.ecommerce.orders.entity.Order;
import com.ecommerce.orders.entity.OrderItem;

import java.time.Instant;
import java.util.List;
import java.util.UUID;

public record VendorReleaseCommand(
        UUID sagaId,
        UUID orderId,
        String orderNumber,
        String reason,
        List<UUID> offerIds,
        Instant occurredAt
) {

    public static VendorReleaseCommand from(Order order, String reason) {
        List<UUID> offerIds = order.getItems().stream()
                .filter(OrderItem::isReserved)
                .map(OrderItem::getOfferId)
                .distinct()
                .toList();

        return new VendorReleaseCommand(
                order.getCorrelationId(),
                order.getId(),
                order.getOrderNumber(),
                reason,
                offerIds,
                Instant.now()
        );
    }
}
