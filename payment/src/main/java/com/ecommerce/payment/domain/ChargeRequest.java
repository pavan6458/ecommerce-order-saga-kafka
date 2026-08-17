package com.ecommerce.payment.domain;

import java.math.BigDecimal;
import java.util.UUID;

public record ChargeRequest(
        String idempotencyKey,
        UUID customerId,
        BigDecimal amount,
        String currency
) {
}
