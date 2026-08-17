package com.ecommerce.payment.messaging.consumer.impl;

import com.ecommerce.payment.dto.messages.PaymentRefundCommand;
import com.ecommerce.payment.dto.messages.PaymentRefundedEvent;
import com.ecommerce.payment.entity.Payment;
import com.ecommerce.payment.messaging.consumer.PaymentMessageListener;
import com.ecommerce.payment.messaging.producer.PaymentReplyPublisher;
import com.ecommerce.payment.service.PaymentService;
import lombok.AllArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

@Service
@AllArgsConstructor
@Slf4j
public class PaymentMessageListenerImpl implements PaymentMessageListener {

    private final PaymentService paymentService;
    private final PaymentReplyPublisher paymentReplyPublisher;

    @Override
    public void refund(PaymentRefundCommand command) {
        Payment payment = paymentService.refund(command.paymentId(), command.reason());

        log.info("Refunded {} {} for order {} (payment {})",
                payment.getAmount(), payment.getCurrency(), command.orderNumber(), payment.getId());

        paymentReplyPublisher.publishRefunded(PaymentRefundedEvent.from(command, payment));
    }
}
