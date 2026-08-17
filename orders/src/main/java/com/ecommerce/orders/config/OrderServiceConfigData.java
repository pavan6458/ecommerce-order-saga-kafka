package com.ecommerce.orders.config;

import lombok.Data;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Configuration;

@Data
@Configuration
public class OrderServiceConfigData {

    @Value("${service.topic.post.order}")
    private String orderTopicName;

    @Value("${service.topic.inventory.out-of-stock}")
    private String inventoryOutOfStockTopicName;

    @Value("${service.topic.inventory.reserved}")
    private String inventoryReservedTopicName;

    @Value("${service.topic.inventory.release-command}")
    private String inventoryReleaseCommandTopicName;

    @Value("${service.topic.inventory.released}")
    private String inventoryReleasedTopicName;

    @Value("${service.topic.vendor.accept-command}")
    private String vendorAcceptCommandTopicName;

    @Value("${service.topic.vendor.accepted}")
    private String vendorAcceptedTopicName;

    @Value("${service.topic.vendor.rejected}")
    private String vendorRejectedTopicName;

    @Value("${service.topic.vendor.release-command}")
    private String vendorReleaseCommandTopicName;

    @Value("${service.topic.payment.refund-command}")
    private String paymentRefundCommandTopicName;

    @Value("${service.topic.payment.refunded}")
    private String paymentRefundedTopicName;

    @Value("${service.topic.shipping.create-command}")
    private String shippingCreateCommandTopicName;

    @Value("${service.topic.shipping.created}")
    private String shippingCreatedTopicName;

    @Value("${service.topic.shipping.creation-failed}")
    private String shippingCreationFailedTopicName;

    @Value("${service.topic.shipping.cancel-command}")
    private String shippingCancelCommandTopicName;

    @Value("${service.topic.shipping.cancelled}")
    private String shippingCancelledTopicName;

    @Value("${service.topic.invoice.generate-command}")
    private String invoiceGenerateCommandTopicName;

    @Value("${service.topic.invoice.generated}")
    private String invoiceGeneratedTopicName;

    @Value("${service.topic.invoice.generation-failed}")
    private String invoiceGenerationFailedTopicName;

    @Value("${service.topic.order.events}")
    private String orderEventsTopicName;

    @Value("${service.topic.inventory.catalogue-updated}")
    private String inventoryCatalogueUpdatedTopicName;
}
