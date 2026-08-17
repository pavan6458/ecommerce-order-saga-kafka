package com.ecommerce.vendor.dto;

import jakarta.validation.constraints.NotNull;

import java.util.UUID;

public record CreateVendorOfferRequest(

        @NotNull(message = "vendorId is required")
        UUID vendorId,

        @NotNull(message = "offerId is required")
        UUID offerId
) {
}
