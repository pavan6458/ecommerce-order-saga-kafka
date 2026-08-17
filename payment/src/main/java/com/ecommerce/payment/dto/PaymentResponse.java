package com.ecommerce.payment.dto;

import com.ecommerce.payment.domain.PaymentStatus;
import com.ecommerce.payment.entity.Payment;

import java.math.BigDecimal;
import java.time.Instant;
import java.util.UUID;

public record PaymentResponse(
        UUID id,
        String idempotencyKey,
        UUID customerId,
        BigDecimal amount,
        String currency,
        PaymentStatus status,
        String gatewayReference,
        String failureReason,
        Instant chargedAt,
        Instant refundedAt,
        Instant createdAt
) {

    public static PaymentResponse from(Payment payment) {
        return new PaymentResponse(
                payment.getId(),
                payment.getIdempotencyKey(),
                payment.getCustomerId(),
                payment.getAmount(),
                payment.getCurrency(),
                payment.getStatus(),
                payment.getGatewayReference(),
                payment.getFailureReason(),
                payment.getChargedAt(),
                payment.getRefundedAt(),
                payment.getCreatedAt()
        );
    }
}
