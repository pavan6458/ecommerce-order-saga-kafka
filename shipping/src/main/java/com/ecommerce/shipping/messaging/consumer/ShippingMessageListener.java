package com.ecommerce.shipping.messaging.consumer;

import com.ecommerce.shipping.dto.messages.ShippingCancelCommand;
import com.ecommerce.shipping.dto.messages.ShippingCreateCommand;

public interface ShippingMessageListener {

    void createShipment(ShippingCreateCommand shippingCreateCommand);

    void cancelShipment(ShippingCancelCommand shippingCancelCommand);
}
