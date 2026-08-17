package com.ecommerce.payment.messaging.producer.impl;

import com.ecommerce.payment.config.PaymentServiceConfigData;
import com.ecommerce.payment.dto.messages.PaymentRefundedEvent;
import com.ecommerce.payment.messaging.producer.PaymentReplyPublisher;
import lombok.AllArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.apache.kafka.clients.producer.ProducerRecord;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.stereotype.Component;
import tools.jackson.databind.ObjectMapper;

@Component
@AllArgsConstructor
@Slf4j
public class PaymentReplyKafkaPublisher implements PaymentReplyPublisher {

    private final PaymentServiceConfigData paymentServiceConfigData;
    private final KafkaTemplate<String, String> kafkaTemplate;
    private final ObjectMapper objectMapper;

    @Override
    public void publishRefunded(PaymentRefundedEvent event) {
        String topic = paymentServiceConfigData.getPaymentRefundedTopicName();
        String message = objectMapper.writeValueAsString(event);

        ProducerRecord<String, String> record = new ProducerRecord<>(topic, event.orderNumber(), message);

        kafkaTemplate.send(record).whenComplete((result, ex) -> {
            if (ex != null) {
                log.error("Failed to publish refund confirmation for order {} (payment {}) to topic {}",
                        event.orderNumber(), event.paymentId(), topic, ex);
            } else {
                log.info("Published refund confirmation for order {} (payment {}) to {}-{}@{}",
                        event.orderNumber(), event.paymentId(), topic,
                        result.getRecordMetadata().partition(), result.getRecordMetadata().offset());
            }
        });
    }
}
