package com.ecommerce.inventory.domain;

import java.util.UUID;

/** Raised when a lookup or stock adjustment targets an offerId with no inventory row. */
public class InventoryNotFoundException extends RuntimeException {

    public InventoryNotFoundException(UUID offerId) {
        super("No inventory found for offerId: " + offerId);
    }
}
