package com.ecommerce.payment.domain;

public enum PaymentStatus {

    CAPTURED,

    FAILED,

    REFUNDED;

    public static final int MAX_LENGTH = 10;
}
