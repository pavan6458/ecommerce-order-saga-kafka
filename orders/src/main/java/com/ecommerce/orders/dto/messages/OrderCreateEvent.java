package com.ecommerce.orders.dto.messages;

import com.ecommerce.orders.dto.OrderItemResponse;
import com.ecommerce.orders.entity.OrderItem;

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
    public static OrderCreateEvent from(OrderItemResponse item, String orderId) {
        return new OrderCreateEvent(
                item.id(),
                item.productId(),
                item.productName(),
                item.quantity(),
                item.unitPrice(),
                item.totalPrice(),
                orderId
        );
    }
}
