package com.ecommerce.inventory.config;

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

    @Value("${service.topic.vendor.offers-published}")
    private String vendorOffersPublishedTopicName;

    @Value("${service.topic.inventory.catalogue-updated}")
    private String inventoryCatalogueUpdatedTopicName;
}
