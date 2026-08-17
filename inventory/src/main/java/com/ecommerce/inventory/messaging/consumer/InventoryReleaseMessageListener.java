package com.ecommerce.inventory.messaging.consumer;

import com.ecommerce.inventory.dto.messages.InventoryReleaseCommand;

public interface InventoryReleaseMessageListener {
    void releaseStock(InventoryReleaseCommand inventoryReleaseCommand);
}
