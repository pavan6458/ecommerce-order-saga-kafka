package com.ecommerce.invoice.messaging.producer.impl;

import com.ecommerce.invoice.config.InvoiceServiceConfigData;
import com.ecommerce.invoice.dto.messages.InvoiceGeneratedEvent;
import com.ecommerce.invoice.dto.messages.InvoiceGenerationFailedEvent;
import com.ecommerce.invoice.messaging.producer.InvoiceReplyPublisher;
import lombok.AllArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.apache.kafka.clients.producer.ProducerRecord;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.stereotype.Component;
import tools.jackson.databind.ObjectMapper;

@Component
@AllArgsConstructor
@Slf4j
public class InvoiceReplyKafkaPublisher implements InvoiceReplyPublisher {

    private final InvoiceServiceConfigData invoiceServiceConfigData;
    private final KafkaTemplate<String, String> kafkaTemplate;
    private final ObjectMapper objectMapper;

    @Override
    public void publishGenerated(InvoiceGeneratedEvent invoiceGeneratedEvent) {
        send(invoiceServiceConfigData.getInvoiceGeneratedTopicName(),
                invoiceGeneratedEvent.orderNumber(),
                invoiceGeneratedEvent,
                "invoice confirmation");
    }

    @Override
    public void publishGenerationFailed(InvoiceGenerationFailedEvent invoiceGenerationFailedEvent) {
        send(invoiceServiceConfigData.getInvoiceGenerationFailedTopicName(),
                invoiceGenerationFailedEvent.orderNumber(),
                invoiceGenerationFailedEvent,
                "invoice failure");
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
