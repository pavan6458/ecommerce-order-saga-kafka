package com.ecommerce.inventory.messaging.producer.impl;

import com.ecommerce.inventory.config.OrderServiceConfigData;
import com.ecommerce.inventory.dto.messages.CatalogueUpdatedEvent;
import com.ecommerce.inventory.messaging.producer.InventoryCataloguePublisher;
import lombok.AllArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.apache.kafka.clients.producer.ProducerRecord;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.stereotype.Component;
import tools.jackson.databind.ObjectMapper;

@Component
@AllArgsConstructor
@Slf4j
public class InventoryCatalogueKafkaPublisher implements InventoryCataloguePublisher {

    private final OrderServiceConfigData orderServiceConfigData;
    private final KafkaTemplate<String, String> kafkaTemplate;
    private final ObjectMapper objectMapper;

    @Override
    public void publishCatalogueUpdated(CatalogueUpdatedEvent event) {
        String topic = orderServiceConfigData.getInventoryCatalogueUpdatedTopicName();
        String key = event.vendorId().toString();
        String message = objectMapper.writeValueAsString(event);

        ProducerRecord<String, String> record = new ProducerRecord<>(topic, key, message);

        kafkaTemplate.send(record).whenComplete((result, ex) -> {
            if (ex != null) {
                log.error("Failed to publish catalogue update for batch {} ({} product(s)) to topic {}",
                        event.batchId(), event.products().size(), topic, ex);
            } else {
                log.info("Published catalogue update for batch {} ({} product(s)) to {}-{}@{}",
                        event.batchId(), event.products().size(), topic,
                        result.getRecordMetadata().partition(), result.getRecordMetadata().offset());
            }
        });
    }
}
