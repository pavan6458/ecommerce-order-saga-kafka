package com.ecommerce.inventory.messaging.producer.impl;

import com.ecommerce.inventory.config.OrderServiceConfigData;
import com.ecommerce.inventory.dto.messages.InventoryOutOfStockEvent;
import com.ecommerce.inventory.dto.messages.InventoryReleasedEvent;
import com.ecommerce.inventory.dto.messages.InventoryReservedEvent;
import com.ecommerce.inventory.messaging.producer.InventoryReplyPublisher;
import lombok.AllArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.apache.kafka.clients.producer.ProducerRecord;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.stereotype.Component;
import tools.jackson.databind.ObjectMapper;

@Component
@AllArgsConstructor
@Slf4j
public class InventoryReplyKafkaPublisher implements InventoryReplyPublisher {

    private final OrderServiceConfigData orderServiceConfigData;
    private final KafkaTemplate<String, String> kafkaTemplate;
    private final ObjectMapper objectMapper;

    @Override
    public void publishReserved(InventoryReservedEvent inventoryReservedEvent) {
        send(orderServiceConfigData.getInventoryReservedTopicName(),
                inventoryReservedEvent.orderNumber(),
                inventoryReservedEvent,
                "reservation confirmation",
                "product " + inventoryReservedEvent.productId());
    }

    @Override
    public void publishOutOfStock(InventoryOutOfStockEvent inventoryOutOfStockEvent) {
        send(orderServiceConfigData.getInventoryOutOfStockTopicName(),
                inventoryOutOfStockEvent.orderNumber(),
                inventoryOutOfStockEvent,
                "out-of-stock reply",
                "product " + inventoryOutOfStockEvent.productId());
    }

    @Override
    public void publishReleased(InventoryReleasedEvent inventoryReleasedEvent) {
        send(orderServiceConfigData.getInventoryReleasedTopicName(),
                inventoryReleasedEvent.orderNumber(),
                inventoryReleasedEvent,
                "release confirmation",
                "%d line(s)".formatted(inventoryReleasedEvent.releasedLineCount()));
    }

    private void send(String topic, String orderNumber, Object payload, String description, String detail) {
        String message = objectMapper.writeValueAsString(payload);
        ProducerRecord<String, String> record = new ProducerRecord<>(topic, orderNumber, message);

        kafkaTemplate.send(record).whenComplete((result, ex) -> {
            if (ex != null) {
                log.error("Failed to publish {} for order {} ({}) to topic {}",
                        description, orderNumber, detail, topic, ex);
            } else {
                log.info("Published {} for order {} ({}) to {}-{}@{}",
                        description, orderNumber, detail, topic,
                        result.getRecordMetadata().partition(), result.getRecordMetadata().offset());
            }
        });
    }
}
