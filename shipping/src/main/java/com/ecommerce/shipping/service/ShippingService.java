package com.ecommerce.shipping.service;

import com.ecommerce.shipping.carrier.CarrierBooking;
import com.ecommerce.shipping.carrier.CarrierNetwork;
import com.ecommerce.shipping.domain.CarrierRefusedException;
import com.ecommerce.shipping.domain.ShipmentBookingRequest;
import com.ecommerce.shipping.domain.ShipmentNotFoundException;
import com.ecommerce.shipping.domain.ShipmentStatus;
import com.ecommerce.shipping.dto.ShipmentResponse;
import com.ecommerce.shipping.entity.Shipment;
import com.ecommerce.shipping.repository.ShipmentRepository;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Instant;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

@Service
public class ShippingService {

    private static final Logger log = LoggerFactory.getLogger(ShippingService.class);

    private final ShipmentRepository shipmentRepository;
    private final CarrierNetwork carrierNetwork;

    public ShippingService(ShipmentRepository shipmentRepository, CarrierNetwork carrierNetwork) {
        this.shipmentRepository = shipmentRepository;
        this.carrierNetwork = carrierNetwork;
    }

    @Transactional
    public Shipment book(ShipmentBookingRequest request) {
        Optional<Shipment> existing = shipmentRepository.findByOrderNumber(request.orderNumber());
        if (existing.isPresent()) {
            log.info("Order {} already has a {} shipment; not booking again",
                    request.orderNumber(), existing.get().getStatus());
            return existing.get();
        }

        CarrierBooking booking = carrierNetwork.book(
                request.orderNumber(), request.city(), request.postalCode(), request.countryCode());

        if (!booking.accepted()) {
            throw new CarrierRefusedException(booking.reason());
        }

        Shipment shipment = new Shipment();
        shipment.setSagaId(request.sagaId());
        shipment.setOrderId(request.orderId());
        shipment.setOrderNumber(request.orderNumber());
        shipment.setCarrier(booking.carrier());
        shipment.setTrackingId(booking.trackingId());
        shipment.setStatus(ShipmentStatus.CREATED);
        shipment.setRecipientName(request.recipientName());
        shipment.setDestinationCity(request.city());
        shipment.setDestinationPostalCode(request.postalCode());
        shipment.setDestinationCountryCode(request.countryCode());

        return shipmentRepository.save(shipment);
    }

    @Transactional
    public Optional<Shipment> cancel(String orderNumber, String reason) {
        Optional<Shipment> found = shipmentRepository.findByOrderNumber(orderNumber);
        if (found.isEmpty()) {
            log.warn("No shipment to cancel for order {}; treating as already undone", orderNumber);
            return Optional.empty();
        }

        Shipment shipment = found.get();
        if (shipment.getStatus() == ShipmentStatus.CANCELLED) {
            log.info("Shipment for order {} is already cancelled; ignoring duplicate command", orderNumber);
            return Optional.of(shipment);
        }

        carrierNetwork.cancel(shipment.getCarrier(), shipment.getTrackingId());

        shipment.setStatus(ShipmentStatus.CANCELLED);
        shipment.setCancelledAt(Instant.now());
        log.info("Cancelled shipment {} for order {}: {}", shipment.getTrackingId(), orderNumber, reason);

        return Optional.of(shipmentRepository.save(shipment));
    }

    @Transactional(readOnly = true)
    public ShipmentResponse getByOrderNumber(String orderNumber) {
        return ShipmentResponse.from(getEntryOrThrow(orderNumber));
    }

    @Transactional(readOnly = true)
    public ShipmentResponse getById(UUID id) {
        Shipment shipment = shipmentRepository.findById(id)
                .orElseThrow(() -> new ShipmentNotFoundException("No shipment found for id: " + id));
        return ShipmentResponse.from(shipment);
    }

    @Transactional(readOnly = true)
    public ShipmentResponse getByTrackingId(String trackingId) {
        Shipment shipment = shipmentRepository.findByTrackingId(trackingId)
                .orElseThrow(() -> new ShipmentNotFoundException("No shipment found for tracking id: " + trackingId));
        return ShipmentResponse.from(shipment);
    }

    @Transactional(readOnly = true)
    public List<ShipmentResponse> listByStatus(ShipmentStatus status) {
        List<Shipment> shipments = status != null
                ? shipmentRepository.findByStatus(status)
                : shipmentRepository.findAll();
        return shipments.stream().map(ShipmentResponse::from).toList();
    }

    private Shipment getEntryOrThrow(String orderNumber) {
        return shipmentRepository.findByOrderNumber(orderNumber)
                .orElseThrow(() -> new ShipmentNotFoundException("No shipment found for order: " + orderNumber));
    }
}
