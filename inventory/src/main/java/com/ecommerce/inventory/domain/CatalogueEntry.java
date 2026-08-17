package com.ecommerce.inventory.domain;

import java.math.BigDecimal;

public record CatalogueEntry(
        String productId,
        String sku,
        String name,
        BigDecimal price,
        boolean active
) {
}
