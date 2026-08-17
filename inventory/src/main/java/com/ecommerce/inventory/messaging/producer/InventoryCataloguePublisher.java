package com.ecommerce.inventory.messaging.producer;

import com.ecommerce.inventory.dto.messages.CatalogueUpdatedEvent;

public interface InventoryCataloguePublisher {

    void publishCatalogueUpdated(CatalogueUpdatedEvent catalogueUpdatedEvent);
}
