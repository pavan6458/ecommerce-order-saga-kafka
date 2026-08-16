package com.ecommerce.inventory.dto;

import com.ecommerce.inventory.entity.Inventory;

import java.time.Instant;
import java.util.UUID;

public record InventoryResponse(
        UUID id,
        String productId,
        String sku,
        String productName,
        UUID offerId,
        int quantity,
        int minStockQuantity,
        boolean lowStock,
        boolean productActive,
        Instant createdAt,
        Instant updatedAt
) {

    public static InventoryResponse from(Inventory inventory) {
        return new InventoryResponse(
                inventory.getId(),
                inventory.getProduct().getId(),
                inventory.getProduct().getSku(),
                inventory.getProduct().getName(),
                inventory.getOfferId(),
                inventory.getQuantity(),
                inventory.getMinStockQuantity(),
                inventory.getQuantity() <= inventory.getMinStockQuantity(),
                inventory.getProduct().isActive(),
                inventory.getCreatedAt(),
                inventory.getUpdatedAt()
        );
    }
}
