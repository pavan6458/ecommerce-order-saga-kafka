package com.ecommerce.invoice.messaging.consumer;

import com.ecommerce.invoice.dto.messages.InvoiceGenerateCommand;

public interface InvoiceMessageListener {
    void generateInvoice(InvoiceGenerateCommand invoiceGenerateCommand);
}
