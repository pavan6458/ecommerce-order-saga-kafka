package com.ecommerce.vendor.messaging.consumer;

import com.ecommerce.vendor.dto.messages.VendorReleaseCommand;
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
public class VendorReleaseCommandListener {

    private final VendorMessageListener vendorMessageListener;
    private final ObjectMapper objectMapper;

    @KafkaListener(topics = "#{@vendorServiceConfigData.vendorReleaseCommandTopicName}")
    public void listenVendorReleaseCommand(String message, Acknowledgment acknowledgment) {
        log.debug("Received vendor release command: {}", message);

        try {
            VendorReleaseCommand command = objectMapper.readValue(message, VendorReleaseCommand.class);
            vendorMessageListener.notifyCancellation(command);
        } catch (JacksonException ex) {
            log.error("Discarding unparseable vendor release command; sellers will not be told the "
                    + "order was cancelled: {}", message, ex);
        }

        acknowledgment.acknowledge();
    }
}
