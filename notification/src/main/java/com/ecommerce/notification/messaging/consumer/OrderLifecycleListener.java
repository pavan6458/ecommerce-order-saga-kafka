package com.ecommerce.notification.messaging.consumer;

import com.ecommerce.notification.dto.messages.OrderLifecycleEvent;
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
public class OrderLifecycleListener {

    private final OrderEventMessageListener orderEventMessageListener;
    private final ObjectMapper objectMapper;

    @KafkaListener(topics = "#{@notificationServiceConfigData.orderEventsTopicName}")
    public void listenOrderEvents(String message, Acknowledgment acknowledgment) {
        log.debug("Received order milestone: {}", message);

        try {
            OrderLifecycleEvent event = objectMapper.readValue(message, OrderLifecycleEvent.class);
            orderEventMessageListener.handleMilestone(event);
        } catch (JacksonException ex) {
            log.error("Discarding unparseable order milestone; a customer will miss one message: {}",
                    message, ex);
        }

        acknowledgment.acknowledge();
    }
}
