package com.ecommerce.inventory.domain;

import java.util.UUID;

public class InsufficientStockException extends RuntimeException {

    public InsufficientStockException(UUID offerId, int currentQuantity, int requestedQuantity) {
        super("Cannot decrease offerId %s by %d: only %d units in stock"
                .formatted(offerId, requestedQuantity, currentQuantity));
    }

    public InsufficientStockException(String productId, int requestedQuantity) {
        super("No active offer for product %s can supply %d units"
                .formatted(productId, requestedQuantity));
    }
}
