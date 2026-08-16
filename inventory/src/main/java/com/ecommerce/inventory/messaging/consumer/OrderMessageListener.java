package com.ecommerce.inventory.messaging.consumer;

import com.ecommerce.inventory.dto.messages.OrderCreateEvent;

public interface OrderMessageListener {
    void updateInventory(OrderCreateEvent orderCreateEvent);
}
