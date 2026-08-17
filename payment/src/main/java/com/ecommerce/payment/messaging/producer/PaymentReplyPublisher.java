package com.ecommerce.payment.messaging.producer;

import com.ecommerce.payment.dto.messages.PaymentRefundedEvent;

public interface PaymentReplyPublisher {

    void publishRefunded(PaymentRefundedEvent paymentRefundedEvent);
}
