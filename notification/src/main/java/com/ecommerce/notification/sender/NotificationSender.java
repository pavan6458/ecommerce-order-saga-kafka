package com.ecommerce.notification.sender;

import com.ecommerce.notification.domain.NotificationChannel;

public interface NotificationSender {

    DeliveryResult send(NotificationChannel channel, String recipient, String subject, String body);
}
