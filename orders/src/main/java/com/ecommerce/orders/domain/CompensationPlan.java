package com.ecommerce.orders.domain;

import com.ecommerce.orders.dto.messages.InventoryReleaseCommand;
import com.ecommerce.orders.dto.messages.PaymentRefundCommand;
import com.ecommerce.orders.dto.messages.ShippingCancelCommand;
import com.ecommerce.orders.dto.messages.VendorReleaseCommand;

import java.util.Optional;

public record CompensationPlan(
        Optional<ShippingCancelCommand> shipmentCancel,
        Optional<PaymentRefundCommand> paymentRefund,
        Optional<VendorReleaseCommand> vendorRelease,
        Optional<InventoryReleaseCommand> inventoryRelease
) {

    public static CompensationPlan nothing() {
        return new CompensationPlan(Optional.empty(), Optional.empty(), Optional.empty(), Optional.empty());
    }
}
