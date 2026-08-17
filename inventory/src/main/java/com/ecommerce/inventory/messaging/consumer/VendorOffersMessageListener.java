package com.ecommerce.inventory.messaging.consumer;

import com.ecommerce.inventory.dto.messages.VendorOffersPublishedEvent;

public interface VendorOffersMessageListener {
    void onboardListings(VendorOffersPublishedEvent vendorOffersPublishedEvent);
}
