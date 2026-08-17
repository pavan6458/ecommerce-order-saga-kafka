package com.ecommerce.notification.config;

import lombok.Data;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Configuration;

@Data
@Configuration
public class NotificationServiceConfigData {

    @Value("${service.topic.order.events}")
    private String orderEventsTopicName;
}
