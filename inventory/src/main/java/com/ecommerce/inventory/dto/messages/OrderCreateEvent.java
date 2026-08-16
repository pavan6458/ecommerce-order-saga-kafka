package com.ecommerce.inventory.dto.messages;

import java.math.BigDecimal;
import java.util.UUID;

public record OrderCreateEvent(UUID id,
                               String productId,
                               String productName,
                               int quantity,
                               BigDecimal unitPrice,
                               BigDecimal totalPrice,
                               String orderId
) {
}
