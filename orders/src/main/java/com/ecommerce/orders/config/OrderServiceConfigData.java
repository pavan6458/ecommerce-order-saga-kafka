package com.ecommerce.orders.config;

import lombok.Data;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Configuration;

@Data
@Configuration
public class OrderServiceConfigData {
    @Value("${service.topic.put.order}")
    private String orderTopicName;
}
