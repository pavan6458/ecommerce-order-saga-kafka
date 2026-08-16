package com.ecommerce.orders.messaging;

import com.ecommerce.orders.dto.OrderItemResponse;
import com.ecommerce.orders.dto.OrderResponse;
import com.ecommerce.orders.dto.messages.OrderCreateEvent;

public interface OrderMessageCreatePublisher {
    void publish(OrderCreateEvent orderCreateEvent);
}
