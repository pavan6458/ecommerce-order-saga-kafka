package com.ecommerce.shipping.messaging.consumer;

import com.ecommerce.shipping.dto.messages.ShippingCreateCommand;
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
public class ShippingCreateCommandListener {

    private final ShippingMessageListener shippingMessageListener;
    private final ObjectMapper objectMapper;

    @KafkaListener(topics = "#{@shippingServiceConfigData.shippingCreateCommandTopicName}")
    public void listenShippingCreateCommand(String message, Acknowledgment acknowledgment) {
        log.debug("Received shipping create command: {}", message);

        try {
            ShippingCreateCommand command = objectMapper.readValue(message, ShippingCreateCommand.class);
            shippingMessageListener.createShipment(command);
        } catch (JacksonException ex) {
            log.error("Discarding unparseable shipping create command; the order is paid for and will "
                    + "be neither shipped nor refunded without manual review: {}", message, ex);
        }

        acknowledgment.acknowledge();
    }
}
