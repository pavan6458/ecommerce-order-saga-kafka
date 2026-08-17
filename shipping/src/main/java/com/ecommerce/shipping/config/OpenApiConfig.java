package com.ecommerce.shipping.config;

import io.swagger.v3.oas.models.OpenAPI;
import io.swagger.v3.oas.models.info.Info;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class OpenApiConfig {

    @Bean
    public OpenAPI shippingOpenApi() {
        return new OpenAPI()
                .info(new Info()
                        .title("Shipping Service API")
                        .description("Carrier bookings and tracking for the ecommerce saga pattern")
                        .version("v1"));
    }
}
