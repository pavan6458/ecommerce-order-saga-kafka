package com.ecommerce.inventory.messaging.producer;

import com.ecommerce.inventory.dto.messages.InventoryOutOfStockEvent;
import com.ecommerce.inventory.dto.messages.InventoryReleasedEvent;
import com.ecommerce.inventory.dto.messages.InventoryReservedEvent;

public interface InventoryReplyPublisher {

    void publishReserved(InventoryReservedEvent inventoryReservedEvent);

    void publishOutOfStock(InventoryOutOfStockEvent inventoryOutOfStockEvent);

    void publishReleased(InventoryReleasedEvent inventoryReleasedEvent);
}
