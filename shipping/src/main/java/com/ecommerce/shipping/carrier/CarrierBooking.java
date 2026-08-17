package com.ecommerce.shipping.carrier;

public record CarrierBooking(boolean accepted, String carrier, String trackingId, String reason) {

    public static CarrierBooking accepted(String carrier, String trackingId) {
        return new CarrierBooking(true, carrier, trackingId, null);
    }

    public static CarrierBooking refused(String reason) {
        return new CarrierBooking(false, null, null, reason);
    }
}
