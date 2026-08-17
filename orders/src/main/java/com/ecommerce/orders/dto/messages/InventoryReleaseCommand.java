package com.ecommerce.orders.dto.messages;

import com.ecommerce.orders.entity.Order;
import com.ecommerce.orders.entity.OrderItem;

import java.time.Instant;
import java.util.List;
import java.util.UUID;

public record InventoryReleaseCommand(
        UUID sagaId,
        UUID orderId,
        String orderNumber,
        String reason,
        List<ReleaseLine> lines,
        Instant occurredAt
) {

    public record ReleaseLine(String productId, UUID offerId, int quantity) {
    }

    public static InventoryReleaseCommand from(Order order, String reason) {
        List<ReleaseLine> lines = order.getItems().stream()
                .filter(OrderItem::isReserved)
                .map(item -> new ReleaseLine(item.getProductId(), item.getOfferId(), item.getQuantity()))
                .toList();

        return new InventoryReleaseCommand(
                order.getCorrelationId(),
                order.getId(),
                order.getOrderNumber(),
                reason,
                lines,
                Instant.now()
        );
    }
}
