package com.ecommerce.orders.messaging.kafka;

import com.ecommerce.orders.config.OrderServiceConfigData;
import com.ecommerce.orders.dto.OrderResponse;
import com.ecommerce.orders.messaging.OrderMessageCreatePublisher;
import lombok.AllArgsConstructor;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.stereotype.Component;
import tools.jackson.databind.ObjectMapper;

@Component
@AllArgsConstructor
public class OrderCreatedEventKafkaPublisher implements OrderMessageCreatePublisher {

    private static final Logger log = LoggerFactory.getLogger(OrderCreatedEventKafkaPublisher.class);

    private final OrderServiceConfigData orderServiceConfigData;
    private final KafkaTemplate<String, String> kafkaTemplate;
    private final ObjectMapper objectMapper;

    @Override
    public void publish(OrderResponse orderResponse) {
        String topic = orderServiceConfigData.getOrderTopicName();
        String message = objectMapper.writeValueAsString(orderResponse);

        // Keyed by order id so every event for one order lands on the same partition and stays
        // ordered — Kafka only guarantees ordering within a partition, and a saga depends on it.
        String key = orderResponse.id().toString();

        // send() is asynchronous: without this callback a broker rejection (missing topic, auth
        // failure, timeout) is swallowed by the returned future and the publish silently no-ops.
        kafkaTemplate.send(topic, key, message).whenComplete((result, ex) -> {
            if (ex != null) {
                log.error("Failed to publish order {} to topic {}", key, topic, ex);
            } else {
                log.info("Published order {} to {}-{}@{}", key, topic,
                        result.getRecordMetadata().partition(), result.getRecordMetadata().offset());
            }
        });
    }
}
