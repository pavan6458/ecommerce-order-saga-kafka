package com.ecommerce.orders.messaging.consumer;

import com.ecommerce.orders.dto.messages.CatalogueUpdatedEvent;
import com.ecommerce.orders.service.CatalogueProjectionService;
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
public class CatalogueUpdatedListener {

    private static final Logger log = LoggerFactory.getLogger(CatalogueUpdatedListener.class);

    private final CatalogueProjectionService catalogueProjectionService;
    private final ObjectMapper objectMapper;

    @KafkaListener(topics = "#{@orderServiceConfigData.inventoryCatalogueUpdatedTopicName}")
    public void listenCatalogueUpdated(String message, Acknowledgment acknowledgment) {
        log.debug("Received catalogue update: {}", message);

        try {
            CatalogueUpdatedEvent event = objectMapper.readValue(message, CatalogueUpdatedEvent.class);
            catalogueProjectionService.apply(event);
        } catch (JacksonException ex) {
            log.error("Discarding unparseable catalogue update; the local projection will lag until "
                    + "the next batch: {}", message, ex);
        }

        acknowledgment.acknowledge();
    }
}
