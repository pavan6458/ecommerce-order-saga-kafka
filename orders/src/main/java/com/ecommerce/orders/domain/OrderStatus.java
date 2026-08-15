package com.ecommerce.orders.domain;

import com.ecommerce.orders.entity.Order;

import java.util.Collections;
import java.util.EnumMap;
import java.util.EnumSet;
import java.util.Map;
import java.util.Set;

/**
 * Lifecycle of an {@link Order}.
 *
 * <p>These values are owned by the saga, not by API clients. The only way to move an order
 * between them is {@link Order#transitionTo(OrderStatus)}, which consults the transition
 * table below, so an inbound request can never push an order into an arbitrary state.
 */
public enum OrderStatus {

    PENDING,
    INVENTORY_RESERVATION_PENDING,
    INVENTORY_RESERVED,
    PAYMENT_PENDING,
    PAYMENT_COMPLETED,
    SHIPPING_PENDING,
    CONFIRMED,
    CANCELLATION_PENDING,
    CANCELLED,
    FAILED;

    /** Longest status literal; keeps the VARCHAR(30) column and this enum in sync. */
    public static final int MAX_LENGTH = 30;

    private static final Map<OrderStatus, Set<OrderStatus>> TRANSITIONS;

    static {
        Map<OrderStatus, Set<OrderStatus>> transitions = new EnumMap<>(OrderStatus.class);
        transitions.put(PENDING, EnumSet.of(INVENTORY_RESERVATION_PENDING, CANCELLATION_PENDING, FAILED));
        transitions.put(INVENTORY_RESERVATION_PENDING, EnumSet.of(INVENTORY_RESERVED, CANCELLATION_PENDING, FAILED));
        transitions.put(INVENTORY_RESERVED, EnumSet.of(PAYMENT_PENDING, CANCELLATION_PENDING, FAILED));
        transitions.put(PAYMENT_PENDING, EnumSet.of(PAYMENT_COMPLETED, CANCELLATION_PENDING, FAILED));
        transitions.put(PAYMENT_COMPLETED, EnumSet.of(SHIPPING_PENDING, CANCELLATION_PENDING, FAILED));
        transitions.put(SHIPPING_PENDING, EnumSet.of(CONFIRMED, CANCELLATION_PENDING, FAILED));
        transitions.put(CONFIRMED, EnumSet.of(CANCELLATION_PENDING));
        transitions.put(CANCELLATION_PENDING, EnumSet.of(CANCELLED, FAILED));
        transitions.put(CANCELLED, EnumSet.noneOf(OrderStatus.class));
        transitions.put(FAILED, EnumSet.noneOf(OrderStatus.class));
        TRANSITIONS = Collections.unmodifiableMap(transitions);
    }

    /** {@code true} when no further transition is possible. */
    public boolean isTerminal() {
        return TRANSITIONS.get(this).isEmpty();
    }

    /** The states this status is allowed to move to. */
    public Set<OrderStatus> allowedTargets() {
        return Collections.unmodifiableSet(TRANSITIONS.get(this));
    }

    public boolean canTransitionTo(OrderStatus target) {
        return target != null && TRANSITIONS.get(this).contains(target);
    }
}
