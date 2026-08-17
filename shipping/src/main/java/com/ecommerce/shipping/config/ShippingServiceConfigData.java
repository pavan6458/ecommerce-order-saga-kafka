package com.ecommerce.shipping.config;

import lombok.Data;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Configuration;

@Data
@Configuration
public class ShippingServiceConfigData {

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
}
