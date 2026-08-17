package com.ecommerce.inventory.dto.messages;

import com.ecommerce.inventory.domain.CatalogueEntry;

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

    public static CatalogueUpdatedEvent from(VendorOffersPublishedEvent source, List<CatalogueEntry> entries) {
        List<CatalogueProduct> products = entries.stream()
                .map(entry -> new CatalogueProduct(
                        entry.productId(), entry.sku(), entry.name(), entry.price(), entry.active()))
                .distinct()
                .toList();

        return new CatalogueUpdatedEvent(
                source.batchId(),
                source.vendorId(),
                products,
                Instant.now()
        );
    }
}
