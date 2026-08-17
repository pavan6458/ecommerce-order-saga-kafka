package com.ecommerce.notification.repository;

import com.ecommerce.notification.domain.NotificationStatus;
import com.ecommerce.notification.entity.Notification;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

@Repository
public interface NotificationRepository extends JpaRepository<Notification, UUID> {

    Optional<Notification> findByOrderNumberAndEventType(String orderNumber, String eventType);

    List<Notification> findByOrderNumberOrderByCreatedAtAsc(String orderNumber);

    List<Notification> findByCustomerIdOrderByCreatedAtDesc(UUID customerId);

    List<Notification> findByStatus(NotificationStatus status);
}
