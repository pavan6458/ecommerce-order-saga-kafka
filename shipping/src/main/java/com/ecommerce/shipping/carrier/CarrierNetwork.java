package com.ecommerce.shipping.carrier;

public interface CarrierNetwork {

    CarrierBooking book(String orderNumber, String city, String postalCode, String countryCode);

    void cancel(String carrier, String trackingId);
}
