package com.ecommerce.notification.sender;

public record DeliveryResult(boolean delivered, String reason) {

    public static DeliveryResult success() {
        return new DeliveryResult(true, null);
    }

    public static DeliveryResult failed(String reason) {
        return new DeliveryResult(false, reason);
    }
}
