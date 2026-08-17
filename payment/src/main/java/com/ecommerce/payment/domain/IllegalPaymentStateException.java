package com.ecommerce.payment.domain;

import java.util.UUID;

public class IllegalPaymentStateException extends RuntimeException {

    public IllegalPaymentStateException(UUID paymentId, PaymentStatus current, String attempted) {
        super("Cannot %s payment %s: it is %s".formatted(attempted, paymentId, current));
    }
}
