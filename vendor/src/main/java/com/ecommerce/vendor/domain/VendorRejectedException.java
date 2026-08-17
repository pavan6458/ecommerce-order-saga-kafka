package com.ecommerce.vendor.domain;

import java.util.UUID;

public class VendorRejectedException extends RuntimeException {

    private final UUID offerId;

    public VendorRejectedException(UUID offerId, String reason) {
        super(reason);
        this.offerId = offerId;
    }

    public UUID getOfferId() {
        return offerId;
    }
}
