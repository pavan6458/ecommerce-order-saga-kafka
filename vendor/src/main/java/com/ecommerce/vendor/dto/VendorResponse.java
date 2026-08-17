package com.ecommerce.vendor.dto;

import com.ecommerce.vendor.entity.Vendor;

import java.time.Instant;
import java.util.UUID;

public record VendorResponse(
        UUID id,
        String code,
        String name,
        String email,
        boolean autoAccept,
        int slaMinutes,
        boolean active,
        Instant createdAt,
        Instant updatedAt
) {

    public static VendorResponse from(Vendor vendor) {
        return new VendorResponse(
                vendor.getId(),
                vendor.getCode(),
                vendor.getName(),
                vendor.getEmail(),
                vendor.isAutoAccept(),
                vendor.getSlaMinutes(),
                vendor.isActive(),
                vendor.getCreatedAt(),
                vendor.getUpdatedAt()
        );
    }
}
