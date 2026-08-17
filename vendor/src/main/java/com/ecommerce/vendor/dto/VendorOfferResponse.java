package com.ecommerce.vendor.dto;

import com.ecommerce.vendor.entity.VendorOffer;

import java.time.Instant;
import java.util.UUID;

public record VendorOfferResponse(
        UUID id,
        UUID vendorId,
        String vendorCode,
        String vendorName,
        UUID offerId,
        Instant createdAt
) {

    public static VendorOfferResponse from(VendorOffer vendorOffer) {
        return new VendorOfferResponse(
                vendorOffer.getId(),
                vendorOffer.getVendor().getId(),
                vendorOffer.getVendor().getCode(),
                vendorOffer.getVendor().getName(),
                vendorOffer.getOfferId(),
                vendorOffer.getCreatedAt()
        );
    }
}
