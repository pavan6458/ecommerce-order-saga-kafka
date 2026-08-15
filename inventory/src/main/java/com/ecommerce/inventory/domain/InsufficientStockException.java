package com.ecommerce.inventory.domain;

import java.util.UUID;

/** Raised when a decrease would drive an offer's stock below zero. */
public class InsufficientStockException extends RuntimeException {

    public InsufficientStockException(UUID offerId, int currentQuantity, int requestedQuantity) {
        super("Cannot decrease offerId %s by %d: only %d units in stock"
                .formatted(offerId, requestedQuantity, currentQuantity));
    }
}
