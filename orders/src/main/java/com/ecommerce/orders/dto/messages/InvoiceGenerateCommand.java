package com.ecommerce.orders.dto.messages;

import com.ecommerce.orders.entity.Order;

import java.math.BigDecimal;
import java.time.Instant;
import java.util.List;
import java.util.UUID;

public record InvoiceGenerateCommand(
        UUID sagaId,
        UUID orderId,
        String orderNumber,
        UUID customerId,
        String billingCountryCode,
        String currency,
        List<CommandLine> lines,
        Instant occurredAt
) {

    public record CommandLine(
            String productId,
            String description,
            int quantity,
            BigDecimal unitPrice,
            BigDecimal lineTotal
    ) {
    }

    public static InvoiceGenerateCommand from(Order order) {
        List<CommandLine> lines = order.getItems().stream()
                .map(item -> new CommandLine(
                        item.getProductId(),
                        item.getProductName(),
                        item.getQuantity(),
                        item.getUnitPrice(),
                        item.getTotalPrice()))
                .toList();

        return new InvoiceGenerateCommand(
                order.getCorrelationId(),
                order.getId(),
                order.getOrderNumber(),
                order.getCustomerId(),
                order.getShippingAddress().countryCode(),
                order.getCurrency(),
                lines,
                Instant.now()
        );
    }
}
