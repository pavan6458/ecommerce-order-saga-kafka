package com.ecommerce.vendor.messaging.producer.impl;

import com.ecommerce.vendor.config.VendorServiceConfigData;
import com.ecommerce.vendor.dto.messages.VendorAcceptedEvent;
import com.ecommerce.vendor.dto.messages.VendorRejectedEvent;
import com.ecommerce.vendor.messaging.producer.VendorReplyPublisher;
import lombok.AllArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.apache.kafka.clients.producer.ProducerRecord;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.stereotype.Component;
import tools.jackson.databind.ObjectMapper;

@Component
@AllArgsConstructor
@Slf4j
public class VendorReplyKafkaPublisher implements VendorReplyPublisher {

    private final VendorServiceConfigData vendorServiceConfigData;
    private final KafkaTemplate<String, String> kafkaTemplate;
    private final ObjectMapper objectMapper;

    @Override
    public void publishAccepted(VendorAcceptedEvent vendorAcceptedEvent) {
        send(vendorServiceConfigData.getVendorAcceptedTopicName(),
                vendorAcceptedEvent.orderNumber(),
                vendorAcceptedEvent,
                "vendor acceptance");
    }

    @Override
    public void publishRejected(VendorRejectedEvent vendorRejectedEvent) {
        send(vendorServiceConfigData.getVendorRejectedTopicName(),
                vendorRejectedEvent.orderNumber(),
                vendorRejectedEvent,
                "vendor rejection");
    }

    private void send(String topic, String orderNumber, Object payload, String description) {
        String message = objectMapper.writeValueAsString(payload);
        ProducerRecord<String, String> record = new ProducerRecord<>(topic, orderNumber, message);

        kafkaTemplate.send(record).whenComplete((result, ex) -> {
            if (ex != null) {
                log.error("Failed to publish {} for order {} to topic {}", description, orderNumber, topic, ex);
            } else {
                log.info("Published {} for order {} to {}-{}@{}", description, orderNumber, topic,
                        result.getRecordMetadata().partition(), result.getRecordMetadata().offset());
            }
        });
    }
}
