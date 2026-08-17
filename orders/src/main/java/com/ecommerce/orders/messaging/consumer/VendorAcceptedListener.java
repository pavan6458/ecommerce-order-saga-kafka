package com.ecommerce.orders.messaging.consumer;

import com.ecommerce.orders.domain.IllegalOrderStateTransitionException;
import com.ecommerce.orders.domain.OrderNotFoundException;
import com.ecommerce.orders.dto.messages.VendorAcceptedEvent;
import com.ecommerce.orders.handler.OrderServiceHandler;
import com.ecommerce.orders.messaging.SagaCommandPublisher;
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
public class VendorAcceptedListener {

    private static final Logger log = LoggerFactory.getLogger(VendorAcceptedListener.class);

    private final OrderServiceHandler orderServiceHandler;
    private final SagaCommandPublisher sagaCommandPublisher;
    private final ObjectMapper objectMapper;

    @KafkaListener(topics = "#{@orderServiceConfigData.vendorAcceptedTopicName}")
    public void listenVendorAccepted(String message, Acknowledgment acknowledgment) {
        log.debug("Received vendor acceptance: {}", message);

        try {
            VendorAcceptedEvent event = objectMapper.readValue(message, VendorAcceptedEvent.class);
            orderServiceHandler.markVendorAccepted(event.orderNumber());

            orderServiceHandler.startShipping(event.orderNumber())
                    .ifPresent(sagaCommandPublisher::publishShippingCreate);

        } catch (JacksonException ex) {
            log.error("Discarding unparseable vendor acceptance: {}", message, ex);
        } catch (OrderNotFoundException ex) {
            log.error("Vendor acceptance names an order that does not exist, discarding: {}", ex.getMessage());
        } catch (IllegalOrderStateTransitionException ex) {
            log.warn("Order cannot be marked vendor-accepted from its current state, leaving it unchanged: {}",
                    ex.getMessage());
        }

        acknowledgment.acknowledge();
    }
}
