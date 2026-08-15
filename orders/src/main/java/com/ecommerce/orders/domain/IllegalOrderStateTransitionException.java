package com.ecommerce.orders.domain;

import lombok.Getter;

/**
 * Raised when something tries to move an order into a state that is not reachable from its
 * current one — a saga step arriving out of order, or a client attempting to set the status
 * directly.
 */
@Getter
public class IllegalOrderStateTransitionException extends RuntimeException {

    private final OrderStatus from;
    private final OrderStatus to;

    public IllegalOrderStateTransitionException(OrderStatus from, OrderStatus to) {
        super("Cannot transition order from %s to %s; allowed targets: %s".formatted(from, to, from.allowedTargets()));
        this.from = from;
        this.to = to;
    }
}
