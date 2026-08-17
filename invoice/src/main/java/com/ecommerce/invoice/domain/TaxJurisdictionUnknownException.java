package com.ecommerce.invoice.domain;

public class TaxJurisdictionUnknownException extends RuntimeException {

    public TaxJurisdictionUnknownException(String countryCode) {
        super("No tax rate is configured for billing country %s, so no invoice can be issued"
                .formatted(countryCode));
    }
}
