package com.ecommerce.orders.messaging.consumer;

import com.ecommerce.orders.domain.IllegalOrderStateTransitionException;
import com.ecommerce.orders.domain.OrderNotFoundException;
import com.ecommerce.orders.dto.messages.InvoiceGeneratedEvent;
import com.ecommerce.orders.handler.OrderServiceHandler;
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
public class InvoiceGeneratedListener {

    private static final Logger log = LoggerFactory.getLogger(InvoiceGeneratedListener.class);

    private final OrderServiceHandler orderServiceHandler;
    private final ObjectMapper objectMapper;

    @KafkaListener(topics = "#{@orderServiceConfigData.invoiceGeneratedTopicName}")
    public void listenInvoiceGenerated(String message, Acknowledgment acknowledgment) {
        log.debug("Received invoice confirmation: {}", message);

        try {
            InvoiceGeneratedEvent event = objectMapper.readValue(message, InvoiceGeneratedEvent.class);

            log.info("Order {} invoiced as {}: {} {} incl. {} tax",
                    event.orderNumber(), event.invoiceNumber(),
                    event.totalAmount(), event.currency(), event.taxAmount());

            orderServiceHandler.markConfirmed(event.orderNumber(), event.invoiceNumber());

        } catch (JacksonException ex) {
            log.error("Discarding unparseable invoice confirmation: {}", message, ex);
        } catch (OrderNotFoundException ex) {
            log.error("Invoice confirmation names an order that does not exist, discarding: {}", ex.getMessage());
        } catch (IllegalOrderStateTransitionException ex) {
            log.error("An invoice was issued for an order that cannot be confirmed — it is paid, shipped "
                    + "and now invoiced while the saga has moved on, so this needs manual review: {}",
                    ex.getMessage());
        }

        acknowledgment.acknowledge();
    }
}
