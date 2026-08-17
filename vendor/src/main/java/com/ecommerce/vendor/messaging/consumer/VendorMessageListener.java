package com.ecommerce.vendor.messaging.consumer;

import com.ecommerce.vendor.dto.messages.VendorAcceptCommand;
import com.ecommerce.vendor.dto.messages.VendorReleaseCommand;

public interface VendorMessageListener {

    void decideOnOrder(VendorAcceptCommand vendorAcceptCommand);

    void notifyCancellation(VendorReleaseCommand vendorReleaseCommand);
}
