package com.ecommerce.orders.dto;

import com.ecommerce.orders.domain.OrderStatus;
import com.ecommerce.orders.entity.Order;
import com.ecommerce.orders.entity.ShippingAddress;

import java.math.BigDecimal;
import java.time.Instant;
import java.util.List;
import java.util.UUID;

public record OrderResponse(
        UUID id,
        String orderNumber,
        UUID customerId,
        OrderStatus status,
        BigDecimal totalAmount,
        String currency,
        ShippingAddress shippingAddress,
        UUID paymentId,
        List<OrderItemResponse> items,
        Instant createdAt
) {

    public static OrderResponse from(Order order) {
        return new OrderResponse(
                order.getId(),
                order.getOrderNumber(),
                order.getCustomerId(),
                order.getStatus(),
                order.getTotalAmount(),
                order.getCurrency(),
                order.getShippingAddress(),
                order.getPaymentId(),
                order.getItems().stream().map(OrderItemResponse::from).toList(),
                order.getCreatedAt()
        );
    }
}
