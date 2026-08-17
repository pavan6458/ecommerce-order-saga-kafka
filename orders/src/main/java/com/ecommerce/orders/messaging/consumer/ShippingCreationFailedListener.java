package com.ecommerce.orders.messaging.consumer;

import com.ecommerce.orders.domain.CompensationPlan;
import com.ecommerce.orders.domain.IllegalOrderStateTransitionException;
import com.ecommerce.orders.domain.OrderNotFoundException;
import com.ecommerce.orders.dto.messages.ShippingCreationFailedEvent;
import com.ecommerce.orders.handler.OrderServiceHandler;
import com.ecommerce.orders.messaging.SagaCommandPublisher;
import lombok.AllArgsConstructor;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.kafka.annotation.KafkaListener;
import org.springframework.kafka.support.Acknowledgment;
import org.springframework.stereotype.Component;
import tools.jackson.core.JacksonException;
import tools.jackson.databind.ObjectMapper;

@Component
@AllArgsConstructor
public class ShippingCreationFailedListener {

    private static final Logger log = LoggerFactory.getLogger(ShippingCreationFailedListener.class);

    private final OrderServiceHandler orderServiceHandler;
    private final SagaCommandPublisher sagaCommandPublisher;
    private final ObjectMapper objectMapper;

    @KafkaListener(topics = "#{@orderServiceConfigData.shippingCreationFailedTopicName}")
    public void listenShippingCreationFailed(String message, Acknowledgment acknowledgment) {
        log.debug("Received shipment failure: {}", message);

        try {
            ShippingCreationFailedEvent event =
                    objectMapper.readValue(message, ShippingCreationFailedEvent.class);

            log.warn("Cannot ship order {}, unwinding a paid order: {}",
                    event.orderNumber(), event.reason());

            CompensationPlan plan = orderServiceHandler.beginCompensation(event.orderNumber(), event.reason());
            plan.shipmentCancel().ifPresent(sagaCommandPublisher::publishShippingCancel);
            plan.paymentRefund().ifPresent(sagaCommandPublisher::publishPaymentRefund);
            plan.vendorRelease().ifPresent(sagaCommandPublisher::publishVendorRelease);
            plan.inventoryRelease().ifPresent(sagaCommandPublisher::publishInventoryRelease);

        } catch (JacksonException ex) {
            log.error("Discarding unparseable shipment failure; a paid order will be neither shipped "
                    + "nor refunded without manual review: {}", message, ex);
        } catch (OrderNotFoundException ex) {
            log.error("Shipment failure names an order that does not exist, discarding: {}", ex.getMessage());
        } catch (IllegalOrderStateTransitionException ex) {
            log.warn("Order cannot enter compensation from its current state, leaving it unchanged: {}",
                    ex.getMessage());
        }

        acknowledgment.acknowledge();
    }
}
