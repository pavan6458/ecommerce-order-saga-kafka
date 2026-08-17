package com.ecommerce.shipping.dto.messages;

import com.ecommerce.shipping.entity.Shipment;

import java.time.Instant;
import java.util.UUID;

public record ShippingCreatedEvent(
        UUID sagaId,
        UUID orderId,
        String orderNumber,
        UUID shipmentId,
        String carrier,
        String trackingId,
        Instant occurredAt
) {

    public static ShippingCreatedEvent from(Shipment shipment) {
        return new ShippingCreatedEvent(
                shipment.getSagaId(),
                shipment.getOrderId(),
                shipment.getOrderNumber(),
                shipment.getId(),
                shipment.getCarrier(),
                shipment.getTrackingId(),
                Instant.now()
        );
    }
}
