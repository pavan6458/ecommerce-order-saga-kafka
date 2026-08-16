package com.ecommerce.orders.messaging;

import com.ecommerce.orders.dto.messages.OrderCreateEvent;

public interface OrderMessageCreatePublisher {
    void publish(OrderCreateEvent orderCreateEvent);
}
