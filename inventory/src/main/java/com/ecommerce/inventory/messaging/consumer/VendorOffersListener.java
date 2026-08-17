package com.ecommerce.inventory.messaging.consumer;

import com.ecommerce.inventory.dto.messages.VendorOffersPublishedEvent;
import lombok.AllArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.kafka.annotation.KafkaListener;
import org.springframework.kafka.support.Acknowledgment;
import org.springframework.stereotype.Component;
import tools.jackson.core.JacksonException;
import tools.jackson.databind.ObjectMapper;

@Component
@AllArgsConstructor
@Slf4j
public class VendorOffersListener {

    private final VendorOffersMessageListener vendorOffersMessageListener;
    private final ObjectMapper objectMapper;

    @KafkaListener(topics = "#{@orderServiceConfigData.vendorOffersPublishedTopicName}")
    public void listenVendorOffersPublished(String message, Acknowledgment acknowledgment) {
        log.debug("Received vendor offer listing batch: {}", message);

        try {
            VendorOffersPublishedEvent event =
                    objectMapper.readValue(message, VendorOffersPublishedEvent.class);
            vendorOffersMessageListener.onboardListings(event);
        } catch (JacksonException ex) {
            log.error("Discarding unparseable vendor listing batch; the seller's stock will not "
                    + "appear until they upload again: {}", message, ex);
        }

        acknowledgment.acknowledge();
    }
}
