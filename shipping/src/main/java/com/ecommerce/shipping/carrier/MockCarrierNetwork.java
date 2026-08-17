package com.ecommerce.shipping.carrier;

import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;

import java.util.List;
import java.util.Set;
import java.util.UUID;

@Component
@Slf4j
public class MockCarrierNetwork implements CarrierNetwork {

    private static final List<String> CARRIERS = List.of("BLUEDART", "DHL", "FEDEX");

    private final Set<String> serviceableCountries;

    public MockCarrierNetwork(@Value("${carrier.serviceable-countries}") Set<String> serviceableCountries) {
        this.serviceableCountries = serviceableCountries;
    }

    @Override
    public CarrierBooking book(String orderNumber, String city, String postalCode, String countryCode) {
        if (!serviceableCountries.contains(countryCode)) {
            log.info("No carrier serves {} for order {}", countryCode, orderNumber);
            return CarrierBooking.refused(
                    "No carrier serves destination country %s".formatted(countryCode));
        }

        String carrier = CARRIERS.getFirst();
        String trackingId = "TRK-" + UUID.randomUUID().toString().substring(0, 12).toUpperCase();

        log.info("Carrier {} booked order {} to {} {} as {}", carrier, orderNumber, city, postalCode, trackingId);
        return CarrierBooking.accepted(carrier, trackingId);
    }

    @Override
    public void cancel(String carrier, String trackingId) {

        log.info("Carrier {} cancelled consignment {}", carrier, trackingId);
    }
}
