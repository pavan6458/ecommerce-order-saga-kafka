package com.ecommerce.payment.dto.messages;

import com.ecommerce.payment.entity.Payment;

import java.math.BigDecimal;
import java.time.Instant;
import java.util.UUID;

public record PaymentRefundedEvent(
        UUID sagaId,
        UUID orderId,
        String orderNumber,
        UUID paymentId,
        BigDecimal amount,
        String currency,
        Instant occurredAt
) {

    public static PaymentRefundedEvent from(PaymentRefundCommand command, Payment payment) {
        return new PaymentRefundedEvent(
                command.sagaId(),
                command.orderId(),
                command.orderNumber(),
                payment.getId(),
                payment.getAmount(),
                payment.getCurrency(),
                Instant.now()
        );
    }
}
