package com.ecommerce.orders.domain;

import com.ecommerce.orders.entity.Order;

import java.util.Collections;
import java.util.EnumMap;
import java.util.EnumSet;
import java.util.Map;
import java.util.Set;

public enum OrderStatus {

    PENDING,
    INVENTORY_RESERVATION_PENDING,
    INVENTORY_RESERVED,
    VENDOR_ACCEPTANCE_PENDING,
    VENDOR_ACCEPTED,
    SHIPPING_PENDING,
    SHIPPED,
    INVOICE_PENDING,
    CONFIRMED,

    COMPENSATING,

    CANCELLATION_PENDING,
    CANCELLED,
    FAILED;

    public static final int MAX_LENGTH = 30;

    private static final Map<OrderStatus, Set<OrderStatus>> TRANSITIONS;

    static {
        Map<OrderStatus, Set<OrderStatus>> transitions = new EnumMap<>(OrderStatus.class);

        transitions.put(PENDING,
                EnumSet.of(INVENTORY_RESERVATION_PENDING, COMPENSATING, CANCELLATION_PENDING, FAILED));
        transitions.put(INVENTORY_RESERVATION_PENDING,
                EnumSet.of(INVENTORY_RESERVED, COMPENSATING, CANCELLATION_PENDING, FAILED));
        transitions.put(INVENTORY_RESERVED,
                EnumSet.of(VENDOR_ACCEPTANCE_PENDING, COMPENSATING, CANCELLATION_PENDING, FAILED));
        transitions.put(VENDOR_ACCEPTANCE_PENDING,
                EnumSet.of(VENDOR_ACCEPTED, COMPENSATING, CANCELLATION_PENDING, FAILED));

        transitions.put(VENDOR_ACCEPTED,
                EnumSet.of(SHIPPING_PENDING, COMPENSATING, CANCELLATION_PENDING, FAILED));

        transitions.put(SHIPPING_PENDING,
                EnumSet.of(SHIPPED, CONFIRMED, COMPENSATING, CANCELLATION_PENDING, FAILED));
        transitions.put(SHIPPED, EnumSet.of(INVOICE_PENDING, COMPENSATING, CANCELLATION_PENDING, FAILED));
        transitions.put(INVOICE_PENDING, EnumSet.of(CONFIRMED, COMPENSATING, CANCELLATION_PENDING, FAILED));
        transitions.put(CONFIRMED, EnumSet.of(CANCELLATION_PENDING));

        transitions.put(COMPENSATING, EnumSet.of(CANCELLED, FAILED));
        transitions.put(CANCELLATION_PENDING, EnumSet.of(CANCELLED, FAILED));
        transitions.put(CANCELLED, EnumSet.noneOf(OrderStatus.class));
        transitions.put(FAILED, EnumSet.noneOf(OrderStatus.class));
        TRANSITIONS = Collections.unmodifiableMap(transitions);
    }

    public boolean isTerminal() {
        return TRANSITIONS.get(this).isEmpty();
    }

    public Set<OrderStatus> allowedTargets() {
        return Collections.unmodifiableSet(TRANSITIONS.get(this));
    }

    public boolean canTransitionTo(OrderStatus target) {
        return target != null && TRANSITIONS.get(this).contains(target);
    }
}
