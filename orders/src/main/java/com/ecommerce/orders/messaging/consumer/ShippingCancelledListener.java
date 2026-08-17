package com.ecommerce.orders.messaging.consumer;

import com.ecommerce.orders.domain.IllegalOrderStateTransitionException;
import com.ecommerce.orders.domain.OrderNotFoundException;
import com.ecommerce.orders.dto.messages.ShippingCancelledEvent;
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
public class ShippingCancelledListener {

    private static final Logger log = LoggerFactory.getLogger(ShippingCancelledListener.class);

    private final OrderServiceHandler orderServiceHandler;
    private final ObjectMapper objectMapper;

    @KafkaListener(topics = "#{@orderServiceConfigData.shippingCancelledTopicName}")
    public void listenShippingCancelled(String message, Acknowledgment acknowledgment) {
        log.debug("Received shipment cancellation: {}", message);

        try {
            ShippingCancelledEvent event = objectMapper.readValue(message, ShippingCancelledEvent.class);

            log.info("Consignment {} called off for order {}",
                    event.trackingId() != null ? event.trackingId() : "(none booked)", event.orderNumber());

            orderServiceHandler.confirmShipmentCancel(event.orderNumber());

        } catch (JacksonException ex) {
            log.error("Discarding unparseable shipment cancellation: {}", message, ex);
        } catch (OrderNotFoundException ex) {
            log.error("Cancellation names an order that does not exist, discarding: {}", ex.getMessage());
        } catch (IllegalOrderStateTransitionException ex) {
            log.warn("Order cannot be cancelled from its current state, leaving it unchanged: {}",
                    ex.getMessage());
        }

        acknowledgment.acknowledge();
    }
}
