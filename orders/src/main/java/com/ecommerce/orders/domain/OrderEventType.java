package com.ecommerce.orders.domain;

public final class OrderEventType {

    public static final String ORDER_CREATED = "ORDER_CREATED";
    public static final String ORDER_SHIPPED = "ORDER_SHIPPED";
    public static final String ORDER_CONFIRMED = "ORDER_CONFIRMED";
    public static final String ORDER_CANCELLED = "ORDER_CANCELLED";

    public static final String ORDER_FAILED = "ORDER_FAILED";

    public static final String ORDER_DELIVERED = "ORDER_DELIVERED";

    private OrderEventType() {
    }
}
