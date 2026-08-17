package com.ecommerce.orders.messaging;

import com.ecommerce.orders.dto.messages.OrderLifecycleEvent;
import lombok.AllArgsConstructor;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Component;
import org.springframework.transaction.event.TransactionPhase;
import org.springframework.transaction.event.TransactionalEventListener;

@Component
@AllArgsConstructor
public class OrderLifecycleRelay {

    private static final Logger log = LoggerFactory.getLogger(OrderLifecycleRelay.class);

    private final OrderLifecyclePublisher orderLifecyclePublisher;

    @TransactionalEventListener(phase = TransactionPhase.AFTER_COMMIT)
    public void onOrderMilestone(OrderLifecycleEvent orderLifecycleEvent) {
        try {
            orderLifecyclePublisher.publish(orderLifecycleEvent);
        } catch (RuntimeException ex) {
            log.error("Could not announce {} for order {}; the order itself is unaffected",
                    orderLifecycleEvent.eventType(), orderLifecycleEvent.orderNumber(), ex);
        }
    }
}
