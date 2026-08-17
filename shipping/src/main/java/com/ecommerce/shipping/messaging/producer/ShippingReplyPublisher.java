package com.ecommerce.shipping.messaging.producer;

import com.ecommerce.shipping.dto.messages.ShippingCancelledEvent;
import com.ecommerce.shipping.dto.messages.ShippingCreatedEvent;
import com.ecommerce.shipping.dto.messages.ShippingCreationFailedEvent;

public interface ShippingReplyPublisher {

    void publishCreated(ShippingCreatedEvent shippingCreatedEvent);

    void publishCreationFailed(ShippingCreationFailedEvent shippingCreationFailedEvent);

    void publishCancelled(ShippingCancelledEvent shippingCancelledEvent);
}
