package com.ecommerce.vendor.messaging.consumer;

import com.ecommerce.vendor.dto.messages.VendorAcceptCommand;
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
public class VendorCommandListener {

    private final VendorMessageListener vendorMessageListener;
    private final ObjectMapper objectMapper;

    @KafkaListener(topics = "#{@vendorServiceConfigData.vendorAcceptCommandTopicName}")
    public void listenVendorAcceptCommand(String message, Acknowledgment acknowledgment) {
        log.debug("Received vendor accept command: {}", message);

        try {
            VendorAcceptCommand command = objectMapper.readValue(message, VendorAcceptCommand.class);
            vendorMessageListener.decideOnOrder(command);
        } catch (JacksonException ex) {
            log.error("Discarding unparseable vendor accept command: {}", message, ex);
        }

        acknowledgment.acknowledge();
    }
}
