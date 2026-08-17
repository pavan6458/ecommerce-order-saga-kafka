package com.ecommerce.notification.sender;

import com.ecommerce.notification.domain.NotificationChannel;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;

@Component
@Slf4j
public class MockNotificationSender implements NotificationSender {

    @Override
    public DeliveryResult send(NotificationChannel channel, String recipient, String subject, String body) {
        log.info("[{}] to {} | {} | {}", channel, recipient, subject, body);
        return DeliveryResult.success();
    }
}
