package com.ecommerce.inventory.dto;

import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Positive;

/** Shared by the increase and decrease stock endpoints; each endpoint decides the sign, not the caller. */
public record StockAdjustmentRequest(

        @Positive(message = "quantity must be greater than zero")
        @Max(value = 1_000_000, message = "quantity must not exceed 1,000,000")
        int quantity
) {
}
