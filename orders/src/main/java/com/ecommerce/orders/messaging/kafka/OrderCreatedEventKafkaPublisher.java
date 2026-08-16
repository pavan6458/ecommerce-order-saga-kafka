package com.ecommerce.orders.messaging.kafka;

import com.ecommerce.orders.config.OrderServiceConfigData;
import com.ecommerce.orders.dto.OrderItemResponse;
import com.ecommerce.orders.dto.OrderResponse;
import com.ecommerce.orders.dto.messages.OrderCreateEvent;
import com.ecommerce.orders.messaging.OrderMessageCreatePublisher;
import lombok.AllArgsConstructor;
import org.apache.kafka.clients.producer.ProducerRecord;
import org.osgi.annotation.bundle.Header;
import org.apache.kafka.common.header.internals.RecordHeader;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.kafka.support.KafkaHeaders;
import org.springframework.stereotype.Component;
import tools.jackson.databind.ObjectMapper;

import java.nio.charset.StandardCharsets;
import java.util.List;
import java.util.UUID;

@Component
@AllArgsConstructor
public class OrderCreatedEventKafkaPublisher implements OrderMessageCreatePublisher {

    private static final Logger log = LoggerFactory.getLogger(OrderCreatedEventKafkaPublisher.class);

    private final OrderServiceConfigData orderServiceConfigData;
    private final KafkaTemplate<String, String> kafkaTemplate;
    private final ObjectMapper objectMapper;

    @Override
    public void publish(OrderCreateEvent orderCreateEvent) {
        String topic = orderServiceConfigData.getOrderTopicName();
        String message = objectMapper.writeValueAsString(orderCreateEvent);
        String key = orderCreateEvent.productId();

        ProducerRecord<String, String> record =
                new ProducerRecord<>(topic, key, message);

        kafkaTemplate.send(record).whenComplete((result, ex) -> {
            if (ex != null) {
                log.error("Failed to publish order {} to topic {}", key, topic, ex);
            } else {
                log.info("Published order {} to {}-{}@{}", key, topic,
                        result.getRecordMetadata().partition(), result.getRecordMetadata().offset());
            }
        });
    }
}
