package com.ecommerce.invoice.dto;

import com.ecommerce.invoice.entity.InvoiceLine;

import java.math.BigDecimal;
import java.util.UUID;

public record InvoiceLineResponse(
        UUID id,
        String productId,
        String description,
        int quantity,
        BigDecimal unitPrice,
        BigDecimal lineTotal
) {

    public static InvoiceLineResponse from(InvoiceLine line) {
        return new InvoiceLineResponse(
                line.getId(),
                line.getProductId(),
                line.getDescription(),
                line.getQuantity(),
                line.getUnitPrice(),
                line.getLineTotal()
        );
    }
}
