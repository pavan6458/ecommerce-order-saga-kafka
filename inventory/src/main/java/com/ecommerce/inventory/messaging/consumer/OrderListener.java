package com.ecommerce.inventory.messaging.consumer;

import com.ecommerce.inventory.config.OrderServiceConfigData;
import com.ecommerce.inventory.dto.messages.OrderCreateEvent;
import lombok.AllArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.kafka.annotation.KafkaListener;
import org.springframework.kafka.support.Acknowledgment;
import org.springframework.stereotype.Component;
import tools.jackson.databind.ObjectMapper;

@Component
@AllArgsConstructor
@Slf4j
public class OrderListener {
    private final OrderServiceConfigData orderServiceConfigData;
    private final OrderMessageListener orderMessageListener;
    private final ObjectMapper objectMapper;

    @KafkaListener(topics = "#{@orderServiceConfigData.orderTopicName}")
    public void listenOrderEvent(String message, Acknowledgment acknowledgment) {
        log.info("Received message: {}", message);
        receiveMessage(message, acknowledgment);
    }

    public void receiveMessage(String message, Acknowledgment acknowledgment) {
        OrderCreateEvent orderCreateEvent = objectMapper.readValue(message, OrderCreateEvent.class);
        orderMessageListener.updateInventory(orderCreateEvent);
        acknowledgment.acknowledge();
    }


}
