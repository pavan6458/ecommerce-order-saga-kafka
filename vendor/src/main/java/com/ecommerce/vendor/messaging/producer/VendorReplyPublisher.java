package com.ecommerce.vendor.messaging.producer;

import com.ecommerce.vendor.dto.messages.VendorAcceptedEvent;
import com.ecommerce.vendor.dto.messages.VendorRejectedEvent;

public interface VendorReplyPublisher {

    void publishAccepted(VendorAcceptedEvent vendorAcceptedEvent);

    void publishRejected(VendorRejectedEvent vendorRejectedEvent);
}
