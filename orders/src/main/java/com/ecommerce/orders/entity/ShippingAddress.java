package com.ecommerce.orders.entity;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;

import java.util.Objects;

/**
 * Immutable snapshot of where an order ships, stored as JSONB on {@code orders.shipping_address}.
 *
 * <p>It is a snapshot on purpose: the customer's address book may change later, but the address
 * an order shipped to must not. Unknown properties are ignored so rows written by an older
 * version of this service stay readable.
 */
@JsonIgnoreProperties(ignoreUnknown = true)
public record ShippingAddress(
        String recipientName,
        String phone,
        String line1,
        String line2,
        String city,
        String state,
        String postalCode,
        String countryCode
) {

    public ShippingAddress {
        recipientName = required(recipientName, "recipientName");
        line1 = required(line1, "line1");
        city = required(city, "city");
        postalCode = required(postalCode, "postalCode");
        countryCode = required(countryCode, "countryCode").toUpperCase();
        phone = trimToNull(phone);
        line2 = trimToNull(line2);
        state = trimToNull(state);
    }

    private static String required(String value, String field) {
        Objects.requireNonNull(value, () -> "shippingAddress." + field + " is required");
        String trimmed = value.trim();
        if (trimmed.isEmpty()) {
            throw new IllegalArgumentException("shippingAddress." + field + " is required");
        }
        return trimmed;
    }

    private static String trimToNull(String value) {
        if (value == null) {
            return null;
        }
        String trimmed = value.trim();
        return trimmed.isEmpty() ? null : trimmed;
    }
}
