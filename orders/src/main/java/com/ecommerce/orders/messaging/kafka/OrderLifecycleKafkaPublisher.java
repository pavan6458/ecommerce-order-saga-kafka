package com.ecommerce.orders.messaging.kafka;

import com.ecommerce.orders.config.OrderServiceConfigData;
import com.ecommerce.orders.dto.messages.OrderLifecycleEvent;
import com.ecommerce.orders.messaging.OrderLifecyclePublisher;
import lombok.AllArgsConstructor;
import org.apache.kafka.clients.producer.ProducerRecord;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.stereotype.Component;
import tools.jackson.databind.ObjectMapper;

@Component
@AllArgsConstructor
public class OrderLifecycleKafkaPublisher implements OrderLifecyclePublisher {

    private static final Logger log = LoggerFactory.getLogger(OrderLifecycleKafkaPublisher.class);

    private final OrderServiceConfigData orderServiceConfigData;
    private final KafkaTemplate<String, String> kafkaTemplate;
    private final ObjectMapper objectMapper;

    @Override
    public void publish(OrderLifecycleEvent orderLifecycleEvent) {
        String topic = orderServiceConfigData.getOrderEventsTopicName();
        String key = orderLifecycleEvent.orderNumber();
        String message = objectMapper.writeValueAsString(orderLifecycleEvent);

        ProducerRecord<String, String> record = new ProducerRecord<>(topic, key, message);

        kafkaTemplate.send(record).whenComplete((result, ex) -> {
            if (ex != null) {
                log.error("Failed to publish {} for order {} to topic {}",
                        orderLifecycleEvent.eventType(), key, topic, ex);
            } else {
                log.info("Published {} for order {} to {}-{}@{}",
                        orderLifecycleEvent.eventType(), key, topic,
                        result.getRecordMetadata().partition(), result.getRecordMetadata().offset());
            }
        });
    }
}
