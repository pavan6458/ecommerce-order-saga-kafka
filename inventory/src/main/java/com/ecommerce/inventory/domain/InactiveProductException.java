package com.ecommerce.inventory.domain;

import java.util.UUID;

/** Raised when a stock decrease targets a product that has been deactivated. */
public class InactiveProductException extends RuntimeException {

    public InactiveProductException(String  productId) {
        super("Product " + productId + " is inactive and cannot have stock decreased");
    }
}
