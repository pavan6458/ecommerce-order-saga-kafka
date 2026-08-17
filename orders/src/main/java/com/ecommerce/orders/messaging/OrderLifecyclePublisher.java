package com.ecommerce.orders.messaging;

import com.ecommerce.orders.dto.messages.OrderLifecycleEvent;

public interface OrderLifecyclePublisher {

    void publish(OrderLifecycleEvent orderLifecycleEvent);
}
