package com.ecommerce.vendor.dto.messages;

import com.ecommerce.vendor.domain.VendorAcceptance;

import java.time.Instant;
import java.util.List;
import java.util.UUID;

public record VendorAcceptedEvent(
        UUID sagaId,
        UUID orderId,
        String orderNumber,
        List<AcceptedLine> acceptances,
        Instant occurredAt
) {

    public record AcceptedLine(UUID offerId, UUID vendorId, String vendorCode, int slaMinutes) {
    }

    public static VendorAcceptedEvent from(VendorAcceptCommand command, List<VendorAcceptance> acceptances) {
        List<AcceptedLine> lines = acceptances.stream()
                .map(acceptance -> new AcceptedLine(
                        acceptance.offerId(),
                        acceptance.vendorId(),
                        acceptance.vendorCode(),
                        acceptance.slaMinutes()))
                .toList();

        return new VendorAcceptedEvent(
                command.sagaId(),
                command.orderId(),
                command.orderNumber(),
                lines,
                Instant.now()
        );
    }
}
