package com.ecommerce.vendor.domain;

import java.util.UUID;

public record VendorAcceptance(UUID offerId, UUID vendorId, String vendorCode, int slaMinutes) {
}
