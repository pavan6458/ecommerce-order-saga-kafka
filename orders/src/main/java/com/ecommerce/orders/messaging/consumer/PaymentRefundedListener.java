package com.ecommerce.orders.messaging.consumer;

import com.ecommerce.orders.domain.IllegalOrderStateTransitionException;
import com.ecommerce.orders.domain.OrderNotFoundException;
import com.ecommerce.orders.dto.messages.PaymentRefundedEvent;
import com.ecommerce.orders.handler.OrderServiceHandler;
import lombok.AllArgsConstructor;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.kafka.annotation.KafkaListener;
import org.springframework.kafka.support.Acknowledgment;
import org.springframework.stereotype.Component;
import tools.jackson.core.JacksonException;
import tools.jackson.databind.ObjectMapper;

@Component
@AllArgsConstructor
public class PaymentRefundedListener {

    private static final Logger log = LoggerFactory.getLogger(PaymentRefundedListener.class);

    private final OrderServiceHandler orderServiceHandler;
    private final ObjectMapper objectMapper;

    @KafkaListener(topics = "#{@orderServiceConfigData.paymentRefundedTopicName}")
    public void listenPaymentRefunded(String message, Acknowledgment acknowledgment) {
        log.debug("Received refund confirmation: {}", message);

        try {
            PaymentRefundedEvent event = objectMapper.readValue(message, PaymentRefundedEvent.class);

            log.info("Refunded {} {} for order {}", event.amount(), event.currency(), event.orderNumber());

            orderServiceHandler.confirmPaymentRefund(event.orderNumber());

        } catch (JacksonException ex) {
            log.error("Discarding unparseable refund confirmation: {}", message, ex);
        } catch (OrderNotFoundException ex) {
            log.error("Refund confirmation names an order that does not exist, discarding: {}", ex.getMessage());
        } catch (IllegalOrderStateTransitionException ex) {
            log.warn("Order cannot be cancelled from its current state, leaving it unchanged: {}",
                    ex.getMessage());
        }

        acknowledgment.acknowledge();
    }
}
