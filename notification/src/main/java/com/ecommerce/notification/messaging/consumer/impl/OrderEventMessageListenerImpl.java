package com.ecommerce.notification.messaging.consumer.impl;

import com.ecommerce.notification.dto.messages.OrderLifecycleEvent;
import com.ecommerce.notification.messaging.consumer.OrderEventMessageListener;
import com.ecommerce.notification.service.NotificationService;
import lombok.AllArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

@Service
@AllArgsConstructor
@Slf4j
public class OrderEventMessageListenerImpl implements OrderEventMessageListener {

    private final NotificationService notificationService;

    @Override
    public void handleMilestone(OrderLifecycleEvent orderLifecycleEvent) {
        log.debug("Milestone {} for order {}",
                orderLifecycleEvent.eventType(), orderLifecycleEvent.orderNumber());

        notificationService.notifyOf(orderLifecycleEvent);
    }
}
