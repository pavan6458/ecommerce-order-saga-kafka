package com.ecommerce.invoice.config;

import lombok.Data;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Configuration;

@Data
@Configuration
public class InvoiceServiceConfigData {

    @Value("${service.topic.invoice.generate-command}")
    private String invoiceGenerateCommandTopicName;

    @Value("${service.topic.invoice.generated}")
    private String invoiceGeneratedTopicName;

    @Value("${service.topic.invoice.generation-failed}")
    private String invoiceGenerationFailedTopicName;
}
