package com.ecommerce.invoice.config;

import io.swagger.v3.oas.models.OpenAPI;
import io.swagger.v3.oas.models.info.Info;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class OpenApiConfig {

    @Bean
    public OpenAPI invoiceOpenApi() {
        return new OpenAPI()
                .info(new Info()
                        .title("Invoice Service API")
                        .description("Tax documents for the ecommerce saga pattern")
                        .version("v1"));
    }
}
