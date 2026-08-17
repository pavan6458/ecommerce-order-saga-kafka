package com.ecommerce.orders.messaging.kafka;

import com.ecommerce.orders.config.OrderServiceConfigData;
import com.ecommerce.orders.dto.messages.InventoryReleaseCommand;
import com.ecommerce.orders.dto.messages.InvoiceGenerateCommand;
import com.ecommerce.orders.dto.messages.PaymentRefundCommand;
import com.ecommerce.orders.dto.messages.ShippingCancelCommand;
import com.ecommerce.orders.dto.messages.ShippingCreateCommand;
import com.ecommerce.orders.dto.messages.VendorAcceptCommand;
import com.ecommerce.orders.dto.messages.VendorReleaseCommand;
import com.ecommerce.orders.messaging.SagaCommandPublisher;
import lombok.AllArgsConstructor;
import org.apache.kafka.clients.producer.ProducerRecord;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.stereotype.Component;
import tools.jackson.databind.ObjectMapper;

@Component
@AllArgsConstructor
public class SagaCommandKafkaPublisher implements SagaCommandPublisher {

    private static final Logger log = LoggerFactory.getLogger(SagaCommandKafkaPublisher.class);

    private final OrderServiceConfigData orderServiceConfigData;
    private final KafkaTemplate<String, String> kafkaTemplate;
    private final ObjectMapper objectMapper;

    @Override
    public void publishVendorAccept(VendorAcceptCommand vendorAcceptCommand) {
        send(orderServiceConfigData.getVendorAcceptCommandTopicName(),
                vendorAcceptCommand.orderNumber(),
                vendorAcceptCommand,
                "vendor accept command");
    }

    @Override
    public void publishShippingCreate(ShippingCreateCommand shippingCreateCommand) {
        send(orderServiceConfigData.getShippingCreateCommandTopicName(),
                shippingCreateCommand.orderNumber(),
                shippingCreateCommand,
                "shipping create command");
    }

    @Override
    public void publishInvoiceGenerate(InvoiceGenerateCommand invoiceGenerateCommand) {
        send(orderServiceConfigData.getInvoiceGenerateCommandTopicName(),
                invoiceGenerateCommand.orderNumber(),
                invoiceGenerateCommand,
                "invoice generate command");
    }

    @Override
    public void publishShippingCancel(ShippingCancelCommand shippingCancelCommand) {
        send(orderServiceConfigData.getShippingCancelCommandTopicName(),
                shippingCancelCommand.orderNumber(),
                shippingCancelCommand,
                "shipping cancel command");
    }

    @Override
    public void publishPaymentRefund(PaymentRefundCommand paymentRefundCommand) {
        send(orderServiceConfigData.getPaymentRefundCommandTopicName(),
                paymentRefundCommand.orderNumber(),
                paymentRefundCommand,
                "payment refund command");
    }

    @Override
    public void publishVendorRelease(VendorReleaseCommand vendorReleaseCommand) {
        send(orderServiceConfigData.getVendorReleaseCommandTopicName(),
                vendorReleaseCommand.orderNumber(),
                vendorReleaseCommand,
                "vendor release command");
    }

    @Override
    public void publishInventoryRelease(InventoryReleaseCommand inventoryReleaseCommand) {
        send(orderServiceConfigData.getInventoryReleaseCommandTopicName(),
                inventoryReleaseCommand.orderNumber(),
                inventoryReleaseCommand,
                "inventory release command");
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
