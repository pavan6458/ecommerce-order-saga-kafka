package com.ecommerce.payment.messaging.consumer;

import com.ecommerce.payment.dto.messages.PaymentRefundCommand;
import lombok.AllArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.kafka.annotation.KafkaListener;
import org.springframework.kafka.support.Acknowledgment;
import org.springframework.stereotype.Component;
import tools.jackson.core.JacksonException;
import tools.jackson.databind.ObjectMapper;

@Component
@AllArgsConstructor
@Slf4j
public class PaymentRefundCommandListener {

    private final PaymentMessageListener paymentMessageListener;
    private final ObjectMapper objectMapper;

    @KafkaListener(topics = "#{@paymentServiceConfigData.paymentRefundCommandTopicName}")
    public void listenPaymentRefundCommand(String message, Acknowledgment acknowledgment) {
        log.debug("Received payment refund command: {}", message);

        try {
            PaymentRefundCommand command = objectMapper.readValue(message, PaymentRefundCommand.class);
            paymentMessageListener.refund(command);
        } catch (JacksonException ex) {
            log.error("Discarding unparseable payment refund command; a customer may be left out of "
                    + "pocket and this needs manual review: {}", message, ex);
        }

        acknowledgment.acknowledge();
    }
}
