package com.ecommerce.shipping.messaging.producer.impl;

import com.ecommerce.shipping.config.ShippingServiceConfigData;
import com.ecommerce.shipping.dto.messages.ShippingCancelledEvent;
import com.ecommerce.shipping.dto.messages.ShippingCreatedEvent;
import com.ecommerce.shipping.dto.messages.ShippingCreationFailedEvent;
import com.ecommerce.shipping.messaging.producer.ShippingReplyPublisher;
import lombok.AllArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.apache.kafka.clients.producer.ProducerRecord;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.stereotype.Component;
import tools.jackson.databind.ObjectMapper;

@Component
@AllArgsConstructor
@Slf4j
public class ShippingReplyKafkaPublisher implements ShippingReplyPublisher {

    private final ShippingServiceConfigData shippingServiceConfigData;
    private final KafkaTemplate<String, String> kafkaTemplate;
    private final ObjectMapper objectMapper;

    @Override
    public void publishCreated(ShippingCreatedEvent shippingCreatedEvent) {
        send(shippingServiceConfigData.getShippingCreatedTopicName(),
                shippingCreatedEvent.orderNumber(),
                shippingCreatedEvent,
                "shipment confirmation");
    }

    @Override
    public void publishCreationFailed(ShippingCreationFailedEvent shippingCreationFailedEvent) {
        send(shippingServiceConfigData.getShippingCreationFailedTopicName(),
                shippingCreationFailedEvent.orderNumber(),
                shippingCreationFailedEvent,
                "shipment failure");
    }

    @Override
    public void publishCancelled(ShippingCancelledEvent shippingCancelledEvent) {
        send(shippingServiceConfigData.getShippingCancelledTopicName(),
                shippingCancelledEvent.orderNumber(),
                shippingCancelledEvent,
                "shipment cancellation");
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
