package com.ecommerce.notification.controller;

import com.ecommerce.notification.domain.NotificationStatus;
import com.ecommerce.notification.dto.NotificationResponse;
import com.ecommerce.notification.service.NotificationService;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;
import java.util.UUID;

@RestController
@RequestMapping("/api/v1/notifications")
public class NotificationController {

    private final NotificationService notificationService;

    public NotificationController(NotificationService notificationService) {
        this.notificationService = notificationService;
    }

    @GetMapping("/by-order/{orderNumber}")
    public ResponseEntity<List<NotificationResponse>> listForOrder(@PathVariable String orderNumber) {
        return ResponseEntity.ok(notificationService.listForOrder(orderNumber));
    }

    @GetMapping("/by-customer/{customerId}")
    public ResponseEntity<List<NotificationResponse>> listForCustomer(@PathVariable UUID customerId) {
        return ResponseEntity.ok(notificationService.listForCustomer(customerId));
    }

    @GetMapping
    public ResponseEntity<List<NotificationResponse>> listNotifications(
            @RequestParam(required = false) NotificationStatus status) {
        return ResponseEntity.ok(notificationService.listByStatus(status));
    }
}
