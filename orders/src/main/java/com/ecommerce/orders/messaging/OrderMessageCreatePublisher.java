package com.ecommerce.orders.messaging;

import com.ecommerce.orders.dto.OrderResponse;

public interface OrderMessageCreatePublisher {
    void publish(OrderResponse orderResponse);
}
