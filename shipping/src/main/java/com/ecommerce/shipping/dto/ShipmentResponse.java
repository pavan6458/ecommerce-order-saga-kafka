package com.ecommerce.shipping.dto;

import com.ecommerce.shipping.domain.ShipmentStatus;
import com.ecommerce.shipping.entity.Shipment;

import java.time.Instant;
import java.util.UUID;

public record ShipmentResponse(
        UUID id,
        UUID sagaId,
        UUID orderId,
        String orderNumber,
        String carrier,
        String trackingId,
        ShipmentStatus status,
        String recipientName,
        String destinationCity,
        String destinationPostalCode,
        String destinationCountryCode,
        Instant cancelledAt,
        Instant createdAt
) {

    public static ShipmentResponse from(Shipment shipment) {
        return new ShipmentResponse(
                shipment.getId(),
                shipment.getSagaId(),
                shipment.getOrderId(),
                shipment.getOrderNumber(),
                shipment.getCarrier(),
                shipment.getTrackingId(),
                shipment.getStatus(),
                shipment.getRecipientName(),
                shipment.getDestinationCity(),
                shipment.getDestinationPostalCode(),
                shipment.getDestinationCountryCode(),
                shipment.getCancelledAt(),
                shipment.getCreatedAt()
        );
    }
}
