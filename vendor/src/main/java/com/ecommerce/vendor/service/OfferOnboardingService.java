package com.ecommerce.vendor.service;

import com.ecommerce.vendor.domain.OfferListingRow;
import com.ecommerce.vendor.dto.OfferUploadResponse;
import com.ecommerce.vendor.dto.VendorResponse;
import com.ecommerce.vendor.dto.messages.VendorOffersPublishedEvent;
import com.ecommerce.vendor.entity.VendorOffer;
import com.ecommerce.vendor.excel.OfferSheetParser;
import com.ecommerce.vendor.messaging.producer.VendorCataloguePublisher;
import lombok.AllArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import java.io.IOException;
import java.io.InputStream;
import java.time.Instant;
import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

@Service
@AllArgsConstructor
@Slf4j
public class OfferOnboardingService {

    private final OfferSheetParser offerSheetParser;
    private final VendorService vendorService;
    private final VendorCataloguePublisher vendorCataloguePublisher;

    public OfferUploadResponse onboardFromSheet(UUID vendorId, InputStream xlsx) throws IOException {

        VendorResponse vendor = vendorService.getById(vendorId);

        OfferSheetParser.ParseResult parsed = offerSheetParser.parse(xlsx);
        UUID batchId = UUID.randomUUID();

        if (parsed.rows().isEmpty()) {
            log.warn("Upload for vendor {} (batch {}) had no usable rows; {} rejected",
                    vendor.code(), batchId, parsed.errors().size());
            return new OfferUploadResponse(batchId, vendorId, vendor.code(),
                    0, parsed.errors().size(), List.of(), parsed.errors());
        }

        List<VendorOffer> registered = vendorService.registerListings(vendorId, parsed.rows());

        List<VendorOffersPublishedEvent.OfferListing> listings = new ArrayList<>(registered.size());
        List<OfferUploadResponse.AcceptedOffer> accepted = new ArrayList<>(registered.size());

        for (int i = 0; i < registered.size(); i++) {
            OfferListingRow row = parsed.rows().get(i);
            UUID offerId = registered.get(i).getOfferId();

            listings.add(new VendorOffersPublishedEvent.OfferListing(
                    offerId, row.sku(), row.name(), row.description(),
                    row.price(), row.quantity(), row.minStockQuantity()));

            accepted.add(new OfferUploadResponse.AcceptedOffer(offerId, row.sku(), row.quantity()));
        }

        vendorCataloguePublisher.publishOffersListed(new VendorOffersPublishedEvent(
                batchId, vendorId, vendor.code(), listings, Instant.now()));

        log.info("Vendor {} listed {} offer(s) in batch {}; {} row(s) rejected",
                vendor.code(), accepted.size(), batchId, parsed.errors().size());

        return new OfferUploadResponse(batchId, vendorId, vendor.code(),
                accepted.size(), parsed.errors().size(), accepted, parsed.errors());
    }
}
