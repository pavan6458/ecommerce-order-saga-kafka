package com.ecommerce.vendor.config;

import lombok.Data;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Configuration;

@Data
@Configuration
public class VendorServiceConfigData {

    @Value("${service.topic.vendor.accept-command}")
    private String vendorAcceptCommandTopicName;

    @Value("${service.topic.vendor.accepted}")
    private String vendorAcceptedTopicName;

    @Value("${service.topic.vendor.rejected}")
    private String vendorRejectedTopicName;

    @Value("${service.topic.vendor.release-command}")
    private String vendorReleaseCommandTopicName;

    @Value("${service.topic.vendor.offers-published}")
    private String vendorOffersPublishedTopicName;
}
