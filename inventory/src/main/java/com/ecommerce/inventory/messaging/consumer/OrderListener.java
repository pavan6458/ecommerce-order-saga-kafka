package com.ecommerce.inventory.messaging.consumer;

import com.ecommerce.inventory.domain.InactiveProductException;
import com.ecommerce.inventory.domain.InsufficientStockException;
import com.ecommerce.inventory.domain.InventoryNotFoundException;
import com.ecommerce.inventory.domain.ProductNotFoundException;
import com.ecommerce.inventory.dto.messages.OrderCreateEvent;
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
public class OrderListener {

    private final OrderMessageListener orderMessageListener;
    private final ObjectMapper objectMapper;

    @KafkaListener(topics = "#{@orderServiceConfigData.orderTopicName}")
    public void listenOrderEvent(String message, Acknowledgment acknowledgment) {
        log.debug("Received message: {}", message);

        try {
            OrderCreateEvent orderCreateEvent = objectMapper.readValue(message, OrderCreateEvent.class);
            orderMessageListener.updateInventory(orderCreateEvent);
        } catch (JacksonException ex) {
            log.error("Discarding unparseable order event: {}", message, ex);
        } catch (InsufficientStockException | InactiveProductException
                 | InventoryNotFoundException | ProductNotFoundException ex) {
            log.warn("Rejecting order event, no stock reserved: {}", ex.getMessage());
        }

        acknowledgment.acknowledge();
    }
}
