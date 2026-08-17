package com.ecommerce.invoice.messaging.consumer.impl;

import com.ecommerce.invoice.domain.InvoiceGenerationRequest;
import com.ecommerce.invoice.domain.TaxJurisdictionUnknownException;
import com.ecommerce.invoice.dto.messages.InvoiceGenerateCommand;
import com.ecommerce.invoice.dto.messages.InvoiceGeneratedEvent;
import com.ecommerce.invoice.dto.messages.InvoiceGenerationFailedEvent;
import com.ecommerce.invoice.entity.Invoice;
import com.ecommerce.invoice.messaging.consumer.InvoiceMessageListener;
import com.ecommerce.invoice.messaging.producer.InvoiceReplyPublisher;
import com.ecommerce.invoice.service.InvoiceService;
import lombok.AllArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
@AllArgsConstructor
@Slf4j
public class InvoiceMessageListenerImpl implements InvoiceMessageListener {

    private final InvoiceService invoiceService;
    private final InvoiceReplyPublisher invoiceReplyPublisher;

    @Override
    public void generateInvoice(InvoiceGenerateCommand command) {
        try {
            List<InvoiceGenerationRequest.Line> lines = command.lines().stream()
                    .map(line -> new InvoiceGenerationRequest.Line(
                            line.productId(),
                            line.description(),
                            line.quantity(),
                            line.unitPrice(),
                            line.lineTotal()))
                    .toList();

            Invoice invoice = invoiceService.generate(new InvoiceGenerationRequest(
                    command.sagaId(),
                    command.orderId(),
                    command.orderNumber(),
                    command.customerId(),
                    command.billingCountryCode(),
                    command.currency(),
                    lines));

            log.info("Issued invoice {} for order {}: {} {} incl. {} tax",
                    invoice.getInvoiceNumber(), invoice.getOrderNumber(),
                    invoice.getTotalAmount(), invoice.getCurrency(), invoice.getTaxAmount());

            invoiceReplyPublisher.publishGenerated(InvoiceGeneratedEvent.from(invoice));

        } catch (TaxJurisdictionUnknownException ex) {
            log.warn("Cannot invoice order {}: {}", command.orderNumber(), ex.getMessage());
            invoiceReplyPublisher.publishGenerationFailed(
                    InvoiceGenerationFailedEvent.from(command, ex.getMessage()));
        }
    }
}
