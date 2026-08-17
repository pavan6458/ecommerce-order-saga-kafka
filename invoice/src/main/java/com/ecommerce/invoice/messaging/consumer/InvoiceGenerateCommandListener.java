package com.ecommerce.invoice.messaging.consumer;

import com.ecommerce.invoice.dto.messages.InvoiceGenerateCommand;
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
public class InvoiceGenerateCommandListener {

    private final InvoiceMessageListener invoiceMessageListener;
    private final ObjectMapper objectMapper;

    @KafkaListener(topics = "#{@invoiceServiceConfigData.invoiceGenerateCommandTopicName}")
    public void listenInvoiceGenerateCommand(String message, Acknowledgment acknowledgment) {
        log.debug("Received invoice generate command: {}", message);

        try {
            InvoiceGenerateCommand command = objectMapper.readValue(message, InvoiceGenerateCommand.class);
            invoiceMessageListener.generateInvoice(command);
        } catch (JacksonException ex) {
            log.error("Discarding unparseable invoice generate command; a paid, shipped order will "
                    + "have no tax document: {}", message, ex);
        }

        acknowledgment.acknowledge();
    }
}
