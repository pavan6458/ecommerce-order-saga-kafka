package com.ecommerce.payment.messaging.consumer;

import com.ecommerce.payment.dto.messages.PaymentRefundCommand;

public interface PaymentMessageListener {
    void refund(PaymentRefundCommand paymentRefundCommand);
}
