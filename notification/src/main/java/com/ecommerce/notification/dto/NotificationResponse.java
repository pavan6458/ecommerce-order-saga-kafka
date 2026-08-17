package com.ecommerce.notification.dto;

import com.ecommerce.notification.domain.NotificationChannel;
import com.ecommerce.notification.domain.NotificationStatus;
import com.ecommerce.notification.entity.Notification;

import java.time.Instant;
import java.util.UUID;

public record NotificationResponse(
        UUID id,
        String orderNumber,
        UUID customerId,
        String eventType,
        NotificationChannel channel,
        String recipient,
        String subject,
        String body,
        NotificationStatus status,
        String failureReason,
        Instant sentAt,
        Instant createdAt
) {

    public static NotificationResponse from(Notification notification) {
        return new NotificationResponse(
                notification.getId(),
                notification.getOrderNumber(),
                notification.getCustomerId(),
                notification.getEventType(),
                notification.getChannel(),
                notification.getRecipient(),
                notification.getSubject(),
                notification.getBody(),
                notification.getStatus(),
                notification.getFailureReason(),
                notification.getSentAt(),
                notification.getCreatedAt()
        );
    }
}
