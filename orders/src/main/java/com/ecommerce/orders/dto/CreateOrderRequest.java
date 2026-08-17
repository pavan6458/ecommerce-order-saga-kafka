package com.ecommerce.orders.dto;

import com.ecommerce.orders.entity.ShippingAddress;
import jakarta.validation.Valid;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Pattern;

import java.util.List;
import java.util.UUID;

public record CreateOrderRequest(

        @NotNull(message = "customerId is required")
        UUID customerId,

        @NotNull(message = "paymentId is required — take payment before creating the order")
        UUID paymentId,

        @NotNull(message = "shippingAddress is required")
        @Valid
        ShippingAddress shippingAddress,

        @NotBlank(message = "currency is required")
        @Pattern(regexp = "^[A-Za-z]{3}$", message = "currency must be a 3-letter ISO 4217 code")
        String currency,

        @NotEmpty(message = "items must contain at least one line item")
        @Valid
        List<CreateOrderLineItemRequest> items
) {
}
