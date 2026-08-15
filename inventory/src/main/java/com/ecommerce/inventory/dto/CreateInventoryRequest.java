package com.ecommerce.inventory.dto;

import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotNull;

import java.util.UUID;

public record CreateInventoryRequest(

        @NotNull(message = "productId is required")
        UUID productId,

        @NotNull(message = "offerId is required")
        UUID offerId,

        @Min(value = 0, message = "quantity must not be negative")
        @Max(value = 1_000_000, message = "quantity must not exceed 1,000,000")
        int quantity,

        @Min(value = 0, message = "minStockQuantity must not be negative")
        @Max(value = 1_000_000, message = "minStockQuantity must not exceed 1,000,000")
        int minStockQuantity
) {
}
