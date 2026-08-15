package com.ecommerce.orders.dto;

import jakarta.validation.constraints.DecimalMax;
import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;
import jakarta.validation.constraints.Size;

import java.math.BigDecimal;
import java.util.UUID;

/**
 * The {@code quantity}/{@code unitPrice} upper bounds exist to keep {@code quantity * unitPrice}
 * well inside {@code orders.total_amount DECIMAL(12,2)} (max ~9,999,999,999.99) even when summed
 * across several line items — without them, an oversized value passes {@code @Positive} /
 * {@code @DecimalMin} but overflows the column at insert time instead of failing validation.
 */
public record CreateOrderLineItemRequest(

        @NotNull(message = "productId is required")
        String productId,

        @NotBlank(message = "productName is required")
        @Size(max = 255, message = "productName must be at most 255 characters")
        String productName,

        @Positive(message = "quantity must be greater than zero")
        @Max(value = 10_000, message = "quantity must not exceed 10,000")
        int quantity,

        @NotNull(message = "unitPrice is required")
        @DecimalMin(value = "0.01", message = "unitPrice must be greater than zero")
        @DecimalMax(value = "100000.00", message = "unitPrice must not exceed 100,000.00")
        BigDecimal unitPrice
) {
}
