package com.ecommerce.shipping.messaging.consumer;

import com.ecommerce.shipping.dto.messages.ShippingCancelCommand;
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
public class ShippingCancelCommandListener {

    private final ShippingMessageListener shippingMessageListener;
    private final ObjectMapper objectMapper;

    @KafkaListener(topics = "#{@shippingServiceConfigData.shippingCancelCommandTopicName}")
    public void listenShippingCancelCommand(String message, Acknowledgment acknowledgment) {
        log.debug("Received shipping cancel command: {}", message);

        try {
            ShippingCancelCommand command = objectMapper.readValue(message, ShippingCancelCommand.class);
            shippingMessageListener.cancelShipment(command);
        } catch (JacksonException ex) {
            log.error("Discarding unparseable shipping cancel command; a consignment may still be live "
                    + "for a cancelled order: {}", message, ex);
        }

        acknowledgment.acknowledge();
    }
}
