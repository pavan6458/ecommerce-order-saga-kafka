package com.ecommerce.notification.messaging.consumer;

import com.ecommerce.notification.dto.messages.OrderLifecycleEvent;

public interface OrderEventMessageListener {
    void handleMilestone(OrderLifecycleEvent orderLifecycleEvent);
}
