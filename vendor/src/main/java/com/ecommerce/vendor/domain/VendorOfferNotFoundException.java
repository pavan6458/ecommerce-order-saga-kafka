package com.ecommerce.vendor.domain;

import java.util.UUID;

public class VendorOfferNotFoundException extends RuntimeException {

    public VendorOfferNotFoundException(UUID offerId) {
        super("No vendor registered for offerId: " + offerId);
    }
}
