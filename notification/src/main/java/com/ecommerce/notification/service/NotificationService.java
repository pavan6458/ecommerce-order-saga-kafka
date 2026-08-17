package com.ecommerce.notification.service;

import com.ecommerce.notification.domain.NotificationChannel;
import com.ecommerce.notification.domain.NotificationStatus;
import com.ecommerce.notification.dto.NotificationResponse;
import com.ecommerce.notification.dto.messages.OrderLifecycleEvent;
import com.ecommerce.notification.entity.Notification;
import com.ecommerce.notification.repository.NotificationRepository;
import com.ecommerce.notification.sender.DeliveryResult;
import com.ecommerce.notification.sender.NotificationSender;
import com.ecommerce.notification.template.NotificationMessage;
import com.ecommerce.notification.template.NotificationTemplates;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Instant;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

@Service
public class NotificationService {

    private static final Logger log = LoggerFactory.getLogger(NotificationService.class);

    private final NotificationRepository notificationRepository;
    private final NotificationTemplates notificationTemplates;
    private final NotificationSender notificationSender;

    public NotificationService(NotificationRepository notificationRepository,
                               NotificationTemplates notificationTemplates,
                               NotificationSender notificationSender) {
        this.notificationRepository = notificationRepository;
        this.notificationTemplates = notificationTemplates;
        this.notificationSender = notificationSender;
    }

    @Transactional
    public void notifyOf(OrderLifecycleEvent event) {
        Optional<Notification> existing = notificationRepository
                .findByOrderNumberAndEventType(event.orderNumber(), event.eventType());
        if (existing.isPresent()) {
            log.info("Already notified {} for order {}; ignoring duplicate",
                    event.eventType(), event.orderNumber());
            return;
        }

        Optional<NotificationMessage> rendered = notificationTemplates.render(event);
        if (rendered.isEmpty()) {
            log.info("No template for milestone {} on order {}; recording as skipped",
                    event.eventType(), event.orderNumber());
            notificationRepository.save(skipped(event,
                    "No template for milestone " + event.eventType(),
                    "Unrecognised milestone; this build predates it"));
            return;
        }

        NotificationMessage message = rendered.get();

        if (event.contactPhone() == null || event.contactPhone().isBlank()) {
            log.info("No contact details for order {}; recording {} as skipped",
                    event.orderNumber(), event.eventType());
            notificationRepository.save(skipped(event, message.subject(), message.body()));
            return;
        }

        Notification notification = base(event, message);
        notification.setChannel(NotificationChannel.SMS);
        notification.setRecipient(event.contactPhone());

        DeliveryResult result = notificationSender.send(
                NotificationChannel.SMS, event.contactPhone(), message.subject(), message.body());

        if (result.delivered()) {
            notification.setStatus(NotificationStatus.SENT);
            notification.setSentAt(Instant.now());
        } else {
            notification.setStatus(NotificationStatus.FAILED);
            notification.setFailureReason(result.reason());
            log.warn("Could not notify {} about order {}: {}",
                    event.contactPhone(), event.orderNumber(), result.reason());
        }

        notificationRepository.save(notification);
    }

    @Transactional(readOnly = true)
    public List<NotificationResponse> listForOrder(String orderNumber) {
        return notificationRepository.findByOrderNumberOrderByCreatedAtAsc(orderNumber)
                .stream().map(NotificationResponse::from).toList();
    }

    @Transactional(readOnly = true)
    public List<NotificationResponse> listForCustomer(UUID customerId) {
        return notificationRepository.findByCustomerIdOrderByCreatedAtDesc(customerId)
                .stream().map(NotificationResponse::from).toList();
    }

    @Transactional(readOnly = true)
    public List<NotificationResponse> listByStatus(NotificationStatus status) {
        List<Notification> notifications = status != null
                ? notificationRepository.findByStatus(status)
                : notificationRepository.findAll();
        return notifications.stream().map(NotificationResponse::from).toList();
    }

    private Notification skipped(OrderLifecycleEvent event, String subject, String body) {
        Notification notification = base(event, new NotificationMessage(subject, body));
        notification.setChannel(NotificationChannel.SMS);
        notification.setStatus(NotificationStatus.SKIPPED);
        return notification;
    }

    private Notification base(OrderLifecycleEvent event, NotificationMessage message) {
        Notification notification = new Notification();
        notification.setOrderNumber(event.orderNumber());
        notification.setCustomerId(event.customerId());
        notification.setEventType(event.eventType());
        notification.setSubject(message.subject());
        notification.setBody(message.body());
        return notification;
    }
}
