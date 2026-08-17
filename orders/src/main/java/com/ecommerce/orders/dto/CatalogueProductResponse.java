package com.ecommerce.orders.dto;

import com.ecommerce.orders.entity.CatalogueProduct;

import java.math.BigDecimal;
import java.time.Instant;

public record CatalogueProductResponse(
        String productId,
        String sku,
        String name,
        BigDecimal price,
        boolean active,
        Instant updatedAt
) {

    public static CatalogueProductResponse from(CatalogueProduct product) {
        return new CatalogueProductResponse(
                product.getProductId(),
                product.getSku(),
                product.getName(),
                product.getPrice(),
                product.isActive(),
                product.getUpdatedAt()
        );
    }
}
