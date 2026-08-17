package com.ecommerce.invoice.dto.messages;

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
}
