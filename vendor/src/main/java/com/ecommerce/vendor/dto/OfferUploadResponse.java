package com.ecommerce.vendor.dto;

import com.ecommerce.vendor.domain.OfferListingError;

import java.util.List;
import java.util.UUID;

public record OfferUploadResponse(
        UUID batchId,
        UUID vendorId,
        String vendorCode,
        int acceptedCount,
        int rejectedCount,
        List<AcceptedOffer> accepted,
        List<OfferListingError> rejected
) {

    public record AcceptedOffer(UUID offerId, String sku, int quantity) {
    }
}
