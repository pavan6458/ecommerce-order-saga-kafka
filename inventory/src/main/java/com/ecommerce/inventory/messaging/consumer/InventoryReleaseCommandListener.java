package com.ecommerce.inventory.messaging.consumer;

import com.ecommerce.inventory.dto.messages.InventoryReleaseCommand;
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
public class InventoryReleaseCommandListener {

    private final InventoryReleaseMessageListener inventoryReleaseMessageListener;
    private final ObjectMapper objectMapper;

    @KafkaListener(topics = "#{@orderServiceConfigData.inventoryReleaseCommandTopicName}")
    public void listenInventoryReleaseCommand(String message, Acknowledgment acknowledgment) {
        log.debug("Received inventory release command: {}", message);

        try {
            InventoryReleaseCommand command = objectMapper.readValue(message, InventoryReleaseCommand.class);
            inventoryReleaseMessageListener.releaseStock(command);
        } catch (JacksonException ex) {
            log.error("Discarding unparseable inventory release command; the order it belongs to will "
                    + "stay in compensation: {}", message, ex);
        }

        acknowledgment.acknowledge();
    }
}
