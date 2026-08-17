package com.ecommerce.shipping.domain;

public class CarrierRefusedException extends RuntimeException {

    public CarrierRefusedException(String reason) {
        super(reason);
    }
}
