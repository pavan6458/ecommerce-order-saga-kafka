package com.ecommerce.vendor.dto.messages;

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
}
