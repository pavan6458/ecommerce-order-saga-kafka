package com.ecommerce.inventory.domain;

import java.util.UUID;

public class InventoryNotFoundException extends RuntimeException {

    public InventoryNotFoundException(UUID offerId) {
        super("No inventory found for offerId: " + offerId);
    }
}
