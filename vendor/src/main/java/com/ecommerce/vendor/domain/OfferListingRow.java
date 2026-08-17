package com.ecommerce.vendor.domain;

import java.math.BigDecimal;

public record OfferListingRow(
        String sku,
        String name,
        String description,
        BigDecimal price,
        int quantity,
        int minStockQuantity
) {
}
