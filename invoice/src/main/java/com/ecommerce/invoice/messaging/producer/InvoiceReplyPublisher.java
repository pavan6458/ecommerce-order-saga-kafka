package com.ecommerce.invoice.messaging.producer;

import com.ecommerce.invoice.dto.messages.InvoiceGeneratedEvent;
import com.ecommerce.invoice.dto.messages.InvoiceGenerationFailedEvent;

public interface InvoiceReplyPublisher {

    void publishGenerated(InvoiceGeneratedEvent invoiceGeneratedEvent);

    void publishGenerationFailed(InvoiceGenerationFailedEvent invoiceGenerationFailedEvent);
}
