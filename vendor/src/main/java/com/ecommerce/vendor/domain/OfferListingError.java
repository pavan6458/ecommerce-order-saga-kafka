package com.ecommerce.vendor.domain;

public record OfferListingError(int rowNumber, String sku, String reason) {
}
