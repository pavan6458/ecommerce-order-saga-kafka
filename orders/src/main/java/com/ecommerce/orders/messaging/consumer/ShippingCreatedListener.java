package com.ecommerce.orders.messaging.consumer;

import com.ecommerce.orders.domain.IllegalOrderStateTransitionException;
import com.ecommerce.orders.domain.OrderNotFoundException;
import com.ecommerce.orders.dto.messages.ShippingCreatedEvent;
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
public class ShippingCreatedListener {

    private static final Logger log = LoggerFactory.getLogger(ShippingCreatedListener.class);

    private final OrderServiceHandler orderServiceHandler;
    private final SagaCommandPublisher sagaCommandPublisher;
    private final ObjectMapper objectMapper;

    @KafkaListener(topics = "#{@orderServiceConfigData.shippingCreatedTopicName}")
    public void listenShippingCreated(String message, Acknowledgment acknowledgment) {
        log.debug("Received shipment confirmation: {}", message);

        try {
            ShippingCreatedEvent event = objectMapper.readValue(message, ShippingCreatedEvent.class);

            log.info("Order {} shipping booked with {} as {}",
                    event.orderNumber(), event.carrier(), event.trackingId());

            orderServiceHandler.markShipped(event.orderNumber(), event.trackingId());

            orderServiceHandler.startInvoicing(event.orderNumber())
                    .ifPresent(sagaCommandPublisher::publishInvoiceGenerate);

        } catch (JacksonException ex) {
            log.error("Discarding unparseable shipment confirmation: {}", message, ex);
        } catch (OrderNotFoundException ex) {
            log.error("Shipment confirmation names an order that does not exist, discarding: {}", ex.getMessage());
        } catch (IllegalOrderStateTransitionException ex) {
            log.error("A consignment was booked for an order that cannot be confirmed — it is paid for "
                    + "and shipping, but the saga has moved on, so this needs manual review: {}",
                    ex.getMessage());
        }

        acknowledgment.acknowledge();
    }
}
