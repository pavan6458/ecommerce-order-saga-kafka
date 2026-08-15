package com.ecommerce.orders.dto;

import com.ecommerce.orders.entity.ShippingAddress;
import jakarta.validation.Valid;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Pattern;

import java.util.List;
import java.util.UUID;

/**
 * Inbound payload for {@code POST /api/v1/orders}.
 *
 * <p>{@link ShippingAddress} is reused as-is rather than duplicated into a request-only type:
 * it is already a plain, self-validating value object with no persistence concerns leaking
 * through it, so a parallel {@code ShippingAddressRequest} would just be a field-for-field copy.
 */
public record CreateOrderRequest(

        @NotNull(message = "customerId is required")
        UUID customerId,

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
