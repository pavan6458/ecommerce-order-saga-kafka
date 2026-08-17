package com.ecommerce.shipping.messaging.consumer.impl;

import com.ecommerce.shipping.domain.CarrierRefusedException;
import com.ecommerce.shipping.domain.ShipmentBookingRequest;
import com.ecommerce.shipping.dto.messages.ShippingCancelCommand;
import com.ecommerce.shipping.dto.messages.ShippingCancelledEvent;
import com.ecommerce.shipping.dto.messages.ShippingCreateCommand;
import com.ecommerce.shipping.dto.messages.ShippingCreatedEvent;
import com.ecommerce.shipping.dto.messages.ShippingCreationFailedEvent;
import com.ecommerce.shipping.entity.Shipment;
import com.ecommerce.shipping.messaging.consumer.ShippingMessageListener;
import com.ecommerce.shipping.messaging.producer.ShippingReplyPublisher;
import com.ecommerce.shipping.service.ShippingService;
import lombok.AllArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import java.util.Optional;

@Service
@AllArgsConstructor
@Slf4j
public class ShippingMessageListenerImpl implements ShippingMessageListener {

    private final ShippingService shippingService;
    private final ShippingReplyPublisher shippingReplyPublisher;

    @Override
    public void createShipment(ShippingCreateCommand command) {
        try {
            Shipment shipment = shippingService.book(new ShipmentBookingRequest(
                    command.sagaId(),
                    command.orderId(),
                    command.orderNumber(),
                    command.recipientName(),
                    command.city(),
                    command.postalCode(),
                    command.countryCode()));

            log.info("Shipment {} booked with {} for order {}",
                    shipment.getTrackingId(), shipment.getCarrier(), shipment.getOrderNumber());

            shippingReplyPublisher.publishCreated(ShippingCreatedEvent.from(shipment));

        } catch (CarrierRefusedException ex) {
            log.warn("Cannot ship order {}: {}", command.orderNumber(), ex.getMessage());
            shippingReplyPublisher.publishCreationFailed(
                    ShippingCreationFailedEvent.from(command, ex.getMessage()));
        }
    }

    @Override
    public void cancelShipment(ShippingCancelCommand command) {
        Optional<Shipment> cancelled = shippingService.cancel(command.orderNumber(), command.reason());

        String trackingId = cancelled.map(Shipment::getTrackingId).orElse(null);
        shippingReplyPublisher.publishCancelled(ShippingCancelledEvent.from(command, trackingId));
    }
}
