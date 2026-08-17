package com.ecommerce.vendor.messaging.producer;

import com.ecommerce.vendor.dto.messages.VendorOffersPublishedEvent;

public interface VendorCataloguePublisher {

    void publishOffersListed(VendorOffersPublishedEvent vendorOffersPublishedEvent);
}
