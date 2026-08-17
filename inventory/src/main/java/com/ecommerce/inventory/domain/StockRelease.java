package com.ecommerce.inventory.domain;

import java.util.UUID;

public record StockRelease(UUID offerId, int quantity) {
}
