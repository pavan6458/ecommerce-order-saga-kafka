package com.ecommerce.vendor.domain;

import java.util.UUID;

public class VendorNotFoundException extends RuntimeException {

    public VendorNotFoundException(UUID vendorId) {
        super("No vendor found for id: " + vendorId);
    }

    public VendorNotFoundException(String message) {
        super(message);
    }
}
