package com.ecommerce.payment.config;

import lombok.Data;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Configuration;

@Data
@Configuration
public class PaymentServiceConfigData {

    @Value("${service.topic.payment.refund-command}")
    private String paymentRefundCommandTopicName;

    @Value("${service.topic.payment.refunded}")
    private String paymentRefundedTopicName;
}
