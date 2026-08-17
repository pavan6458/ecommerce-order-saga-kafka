package com.ecommerce.orders.domain;

import lombok.Getter;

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
