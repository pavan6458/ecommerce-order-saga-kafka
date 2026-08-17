package com.ecommerce.vendor.messaging.producer.impl;

import com.ecommerce.vendor.config.VendorServiceConfigData;
import com.ecommerce.vendor.dto.messages.VendorOffersPublishedEvent;
import com.ecommerce.vendor.messaging.producer.VendorCataloguePublisher;
import lombok.AllArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.apache.kafka.clients.producer.ProducerRecord;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.stereotype.Component;
import tools.jackson.databind.ObjectMapper;

@Component
@AllArgsConstructor
@Slf4j
public class VendorCatalogueKafkaPublisher implements VendorCataloguePublisher {

    private final VendorServiceConfigData vendorServiceConfigData;
    private final KafkaTemplate<String, String> kafkaTemplate;
    private final ObjectMapper objectMapper;

    @Override
    public void publishOffersListed(VendorOffersPublishedEvent event) {
        String topic = vendorServiceConfigData.getVendorOffersPublishedTopicName();
        String key = event.vendorId().toString();
        String message = objectMapper.writeValueAsString(event);

        ProducerRecord<String, String> record = new ProducerRecord<>(topic, key, message);

        kafkaTemplate.send(record).whenComplete((result, ex) -> {
            if (ex != null) {
                log.error("Failed to publish {} listing(s) for vendor {} (batch {}) to topic {}",
                        event.offers().size(), event.vendorCode(), event.batchId(), topic, ex);
            } else {
                log.info("Published {} listing(s) for vendor {} (batch {}) to {}-{}@{}",
                        event.offers().size(), event.vendorCode(), event.batchId(), topic,
                        result.getRecordMetadata().partition(), result.getRecordMetadata().offset());
            }
        });
    }
}
