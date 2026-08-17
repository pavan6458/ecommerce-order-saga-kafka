package com.ecommerce.shipping.domain;

import java.util.UUID;

public record ShipmentBookingRequest(
        UUID sagaId,
        UUID orderId,
        String orderNumber,
        String recipientName,
        String city,
        String postalCode,
        String countryCode
) {
}
