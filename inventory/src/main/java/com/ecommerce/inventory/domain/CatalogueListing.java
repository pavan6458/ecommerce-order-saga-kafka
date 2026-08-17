package com.ecommerce.inventory.domain;

import java.math.BigDecimal;
import java.util.UUID;

public record CatalogueListing(
        UUID offerId,
        String sku,
        String name,
        String description,
        BigDecimal price,
        int quantity,
        int minStockQuantity
) {
}
