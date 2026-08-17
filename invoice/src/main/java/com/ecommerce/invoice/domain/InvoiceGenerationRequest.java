package com.ecommerce.invoice.domain;

import java.math.BigDecimal;
import java.util.List;
import java.util.UUID;

public record InvoiceGenerationRequest(
        UUID sagaId,
        UUID orderId,
        String orderNumber,
        UUID customerId,
        String billingCountryCode,
        String currency,
        List<Line> lines
) {

    public record Line(String productId, String description, int quantity, BigDecimal unitPrice, BigDecimal lineTotal) {
    }
}
