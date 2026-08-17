package com.ecommerce.orders.messaging.consumer;

import com.ecommerce.orders.domain.IllegalOrderStateTransitionException;
import com.ecommerce.orders.domain.OrderNotFoundException;
import com.ecommerce.orders.dto.messages.InventoryReservedEvent;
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
public class InventoryReservedListener {

    private static final Logger log = LoggerFactory.getLogger(InventoryReservedListener.class);

    private final OrderServiceHandler orderServiceHandler;
    private final SagaCommandPublisher sagaCommandPublisher;
    private final ObjectMapper objectMapper;

    @KafkaListener(topics = "#{@orderServiceConfigData.inventoryReservedTopicName}")
    public void listenInventoryReserved(String message, Acknowledgment acknowledgment) {
        log.debug("Received inventory reservation confirmation: {}", message);

        try {
            InventoryReservedEvent event =
                    objectMapper.readValue(message, InventoryReservedEvent.class);

            orderServiceHandler.markItemReserved(
                    event.orderNumber(), event.productId(), event.offerId());

            orderServiceHandler.startVendorAcceptance(event.orderNumber())
                    .ifPresent(sagaCommandPublisher::publishVendorAccept);

        } catch (JacksonException ex) {
            log.error("Discarding unparseable reservation confirmation: {}", message, ex);
        } catch (OrderNotFoundException ex) {
            log.error("Reservation confirmation names an order that does not exist, discarding: {}",
                    ex.getMessage());
        } catch (IllegalOrderStateTransitionException ex) {
            log.warn("Order cannot be marked reserved from its current state, leaving it unchanged: {}",
                    ex.getMessage());
        }

        acknowledgment.acknowledge();
    }
}
