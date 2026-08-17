package com.ecommerce.orders.dto.messages;

import com.ecommerce.orders.entity.Order;
import com.ecommerce.orders.entity.OrderItem;

import java.math.BigDecimal;
import java.time.Instant;
import java.util.List;
import java.util.UUID;

public record VendorAcceptCommand(
        UUID sagaId,
        UUID orderId,
        String orderNumber,
        UUID customerId,
        BigDecimal totalAmount,
        String currency,
        List<CommandLine> lines,
        Instant occurredAt
) {

    public record CommandLine(String productId, UUID offerId, int quantity) {
    }

    public static VendorAcceptCommand from(Order order) {
        List<CommandLine> lines = order.getItems().stream()
                .filter(OrderItem::isReserved)
                .map(item -> new CommandLine(item.getProductId(), item.getOfferId(), item.getQuantity()))
                .toList();

        return new VendorAcceptCommand(
                order.getCorrelationId(),
                order.getId(),
                order.getOrderNumber(),
                order.getCustomerId(),
                order.getTotalAmount(),
                order.getCurrency(),
                lines,
                Instant.now()
        );
    }
}
