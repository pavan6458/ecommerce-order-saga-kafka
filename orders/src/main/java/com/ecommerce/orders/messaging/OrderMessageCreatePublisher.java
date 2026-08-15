package com.ecommerce.orders.messaging;

import com.ecommerce.orders.dto.OrderItemResponse;
import com.ecommerce.orders.dto.OrderResponse;

public interface OrderMessageCreatePublisher {
    void publish(OrderItemResponse orderResponse);
}
