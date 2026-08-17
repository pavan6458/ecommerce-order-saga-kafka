package com.ecommerce.orders.messaging.consumer;

import com.ecommerce.orders.domain.IllegalOrderStateTransitionException;
import com.ecommerce.orders.domain.OrderNotFoundException;
import com.ecommerce.orders.dto.messages.InventoryReleasedEvent;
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
public class InventoryReleasedListener {

    private static final Logger log = LoggerFactory.getLogger(InventoryReleasedListener.class);

    private final OrderServiceHandler orderServiceHandler;
    private final ObjectMapper objectMapper;

    @KafkaListener(topics = "#{@orderServiceConfigData.inventoryReleasedTopicName}")
    public void listenInventoryReleased(String message, Acknowledgment acknowledgment) {
        log.debug("Received inventory release confirmation: {}", message);

        try {
            InventoryReleasedEvent event = objectMapper.readValue(message, InventoryReleasedEvent.class);

            log.info("Inventory released {} line(s) for order {}",
                    event.releasedLineCount(), event.orderNumber());

            orderServiceHandler.confirmInventoryRelease(event.orderNumber());

        } catch (JacksonException ex) {
            log.error("Discarding unparseable inventory release confirmation: {}", message, ex);
        } catch (OrderNotFoundException ex) {
            log.error("Release confirmation names an order that does not exist, discarding: {}", ex.getMessage());
        } catch (IllegalOrderStateTransitionException ex) {
            log.warn("Order cannot be cancelled from its current state, leaving it unchanged: {}",
                    ex.getMessage());
        }

        acknowledgment.acknowledge();
    }
}
