package com.ecommerce.invoice.dto.messages;

import com.ecommerce.invoice.entity.Invoice;

import java.math.BigDecimal;
import java.time.Instant;
import java.util.UUID;

public record InvoiceGeneratedEvent(
        UUID sagaId,
        UUID orderId,
        String orderNumber,
        UUID invoiceId,
        String invoiceNumber,
        BigDecimal taxAmount,
        BigDecimal totalAmount,
        String currency,
        Instant occurredAt
) {

    public static InvoiceGeneratedEvent from(Invoice invoice) {
        return new InvoiceGeneratedEvent(
                invoice.getSagaId(),
                invoice.getOrderId(),
                invoice.getOrderNumber(),
                invoice.getId(),
                invoice.getInvoiceNumber(),
                invoice.getTaxAmount(),
                invoice.getTotalAmount(),
                invoice.getCurrency(),
                Instant.now()
        );
    }
}
