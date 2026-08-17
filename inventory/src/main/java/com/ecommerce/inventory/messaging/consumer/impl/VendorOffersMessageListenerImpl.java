package com.ecommerce.inventory.messaging.consumer.impl;

import com.ecommerce.inventory.domain.CatalogueEntry;
import com.ecommerce.inventory.domain.CatalogueListing;
import com.ecommerce.inventory.dto.messages.CatalogueUpdatedEvent;
import com.ecommerce.inventory.dto.messages.VendorOffersPublishedEvent;
import com.ecommerce.inventory.messaging.consumer.VendorOffersMessageListener;
import com.ecommerce.inventory.messaging.producer.InventoryCataloguePublisher;
import com.ecommerce.inventory.service.InventoryService;
import lombok.AllArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
@AllArgsConstructor
@Slf4j
public class VendorOffersMessageListenerImpl implements VendorOffersMessageListener {

    private final InventoryService inventoryService;
    private final InventoryCataloguePublisher inventoryCataloguePublisher;

    @Override
    public void onboardListings(VendorOffersPublishedEvent event) {
        List<CatalogueListing> listings = event.offers().stream()
                .map(offer -> new CatalogueListing(
                        offer.offerId(),
                        offer.sku(),
                        offer.name(),
                        offer.description(),
                        offer.price(),
                        offer.quantity(),
                        offer.minStockQuantity()))
                .toList();

        List<CatalogueEntry> entries = inventoryService.onboardListings(listings);

        log.info("Onboarded {} listing(s) from vendor {} (batch {})",
                entries.size(), event.vendorCode(), event.batchId());

        inventoryCataloguePublisher.publishCatalogueUpdated(
                CatalogueUpdatedEvent.from(event, entries));
    }
}
