package com.ecommerce.orders.messaging;

import com.ecommerce.orders.dto.messages.InventoryReleaseCommand;
import com.ecommerce.orders.dto.messages.InvoiceGenerateCommand;
import com.ecommerce.orders.dto.messages.PaymentRefundCommand;
import com.ecommerce.orders.dto.messages.ShippingCancelCommand;
import com.ecommerce.orders.dto.messages.ShippingCreateCommand;
import com.ecommerce.orders.dto.messages.VendorAcceptCommand;
import com.ecommerce.orders.dto.messages.VendorReleaseCommand;

public interface SagaCommandPublisher {

    void publishVendorAccept(VendorAcceptCommand vendorAcceptCommand);

    void publishShippingCreate(ShippingCreateCommand shippingCreateCommand);

    void publishInvoiceGenerate(InvoiceGenerateCommand invoiceGenerateCommand);

    void publishShippingCancel(ShippingCancelCommand shippingCancelCommand);

    void publishVendorRelease(VendorReleaseCommand vendorReleaseCommand);

    void publishInventoryRelease(InventoryReleaseCommand inventoryReleaseCommand);

    void publishPaymentRefund(PaymentRefundCommand paymentRefundCommand);
}
