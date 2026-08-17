package com.ecommerce.inventory.dto.messages;

import java.math.BigDecimal;
import java.time.Instant;
import java.util.List;
import java.util.UUID;

public record VendorOffersPublishedEvent(
        UUID batchId,
        UUID vendorId,
        String vendorCode,
        List<OfferListing> offers,
        Instant occurredAt
) {

    public record OfferListing(
            UUID offerId,
            String sku,
            String name,
            String description,
            BigDecimal price,
            int quantity,
            int minStockQuantity
    ) {
    }
}
