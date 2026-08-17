package com.ecommerce.inventory.domain;

public class InactiveProductException extends RuntimeException {

    public InactiveProductException(String productId) {
        super("Product " + productId + " is inactive and cannot have stock decreased");
    }
}
