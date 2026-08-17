package com.ecommerce.shipping.controller;

import com.ecommerce.shipping.domain.ShipmentStatus;
import com.ecommerce.shipping.dto.ShipmentResponse;
import com.ecommerce.shipping.service.ShippingService;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;
import java.util.UUID;

@RestController
@RequestMapping("/api/v1/shipments")
public class ShipmentController {

    private final ShippingService shippingService;

    public ShipmentController(ShippingService shippingService) {
        this.shippingService = shippingService;
    }

    @GetMapping("/{id}")
    public ResponseEntity<ShipmentResponse> getShipment(@PathVariable UUID id) {
        return ResponseEntity.ok(shippingService.getById(id));
    }

    @GetMapping("/by-order/{orderNumber}")
    public ResponseEntity<ShipmentResponse> getShipmentByOrderNumber(@PathVariable String orderNumber) {
        return ResponseEntity.ok(shippingService.getByOrderNumber(orderNumber));
    }

    @GetMapping("/by-tracking/{trackingId}")
    public ResponseEntity<ShipmentResponse> getShipmentByTrackingId(@PathVariable String trackingId) {
        return ResponseEntity.ok(shippingService.getByTrackingId(trackingId));
    }

    @GetMapping
    public ResponseEntity<List<ShipmentResponse>> listShipments(
            @RequestParam(required = false) ShipmentStatus status) {
        return ResponseEntity.ok(shippingService.listByStatus(status));
    }
}
