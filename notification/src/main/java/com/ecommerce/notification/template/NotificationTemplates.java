package com.ecommerce.notification.template;

import com.ecommerce.notification.dto.messages.OrderLifecycleEvent;
import org.springframework.stereotype.Component;

import java.util.Optional;

@Component
public class NotificationTemplates {

    public Optional<NotificationMessage> render(OrderLifecycleEvent event) {
        return switch (event.eventType()) {
            case OrderEventType.ORDER_CREATED -> Optional.of(new NotificationMessage(
                    "We have your order " + event.orderNumber(),
                    "Hi %s, thanks for your order %s for %s %s. We are getting it ready and will let you know when it ships."
                            .formatted(event.recipientName(), event.orderNumber(),
                                    event.totalAmount(), event.currency())));

            case OrderEventType.ORDER_SHIPPED -> Optional.of(new NotificationMessage(
                    "Order " + event.orderNumber() + " is on its way",
                    "Hi %s, your order %s has shipped. Track it with %s."
                            .formatted(event.recipientName(), event.orderNumber(),
                                    event.detail() != null ? event.detail() : "your order number")));

            case OrderEventType.ORDER_CONFIRMED -> Optional.of(new NotificationMessage(
                    "Order " + event.orderNumber() + " is confirmed",
                    "Hi %s, your order %s is confirmed and your invoice %s is ready."
                            .formatted(event.recipientName(), event.orderNumber(),
                                    event.detail() != null ? event.detail() : "")));

            case OrderEventType.ORDER_CANCELLED -> Optional.of(new NotificationMessage(
                    "Order " + event.orderNumber() + " has been cancelled",
                    "Hi %s, we could not complete your order %s, so it has been cancelled and anything already charged has been returned."
                            .formatted(event.recipientName(), event.orderNumber())));

            case OrderEventType.ORDER_FAILED -> Optional.of(new NotificationMessage(
                    "We could not place order " + event.orderNumber(),
                    "Hi %s, unfortunately we could not place your order %s. %s Nothing has been charged."
                            .formatted(event.recipientName(), event.orderNumber(),
                                    event.detail() != null ? event.detail() : "")));

            default -> Optional.empty();
        };
    }
}
