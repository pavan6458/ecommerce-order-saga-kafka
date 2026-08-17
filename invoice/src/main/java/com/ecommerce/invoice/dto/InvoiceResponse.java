package com.ecommerce.invoice.dto;

import com.ecommerce.invoice.domain.InvoiceStatus;
import com.ecommerce.invoice.entity.Invoice;

import java.math.BigDecimal;
import java.time.Instant;
import java.util.List;
import java.util.UUID;

public record InvoiceResponse(
        UUID id,
        UUID sagaId,
        UUID orderId,
        String orderNumber,
        String invoiceNumber,
        UUID customerId,
        String billingCountryCode,
        BigDecimal subtotal,
        BigDecimal taxRatePercent,
        BigDecimal taxAmount,
        BigDecimal totalAmount,
        String currency,
        InvoiceStatus status,
        List<InvoiceLineResponse> lines,
        Instant voidedAt,
        Instant createdAt
) {

    public static InvoiceResponse from(Invoice invoice) {
        return new InvoiceResponse(
                invoice.getId(),
                invoice.getSagaId(),
                invoice.getOrderId(),
                invoice.getOrderNumber(),
                invoice.getInvoiceNumber(),
                invoice.getCustomerId(),
                invoice.getBillingCountryCode(),
                invoice.getSubtotal(),
                invoice.getTaxRatePercent(),
                invoice.getTaxAmount(),
                invoice.getTotalAmount(),
                invoice.getCurrency(),
                invoice.getStatus(),
                invoice.getLines().stream().map(InvoiceLineResponse::from).toList(),
                invoice.getVoidedAt(),
                invoice.getCreatedAt()
        );
    }
}
