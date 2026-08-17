package com.ecommerce.orders.dto.messages;

import java.math.BigDecimal;
import java.time.Instant;
import java.util.List;
import java.util.UUID;

public record CatalogueUpdatedEvent(
        UUID batchId,
        UUID vendorId,
        List<CatalogueProduct> products,
        Instant occurredAt
) {

    public record CatalogueProduct(
            String productId,
            String sku,
            String name,
            BigDecimal price,
            boolean active
    ) {
    }
}
