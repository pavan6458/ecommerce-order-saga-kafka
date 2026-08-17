package com.ecommerce.vendor.messaging.consumer.impl;

import com.ecommerce.vendor.domain.VendorAcceptance;
import com.ecommerce.vendor.domain.VendorRejectedException;
import com.ecommerce.vendor.dto.messages.VendorAcceptCommand;
import com.ecommerce.vendor.dto.messages.VendorAcceptedEvent;
import com.ecommerce.vendor.dto.messages.VendorRejectedEvent;
import com.ecommerce.vendor.dto.messages.VendorReleaseCommand;
import com.ecommerce.vendor.messaging.consumer.VendorMessageListener;
import com.ecommerce.vendor.messaging.producer.VendorReplyPublisher;
import com.ecommerce.vendor.service.VendorService;
import lombok.AllArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.UUID;

@Service
@AllArgsConstructor
@Slf4j
public class VendorMessageListenerImpl implements VendorMessageListener {

    private final VendorService vendorService;
    private final VendorReplyPublisher vendorReplyPublisher;

    @Override
    public void decideOnOrder(VendorAcceptCommand vendorAcceptCommand) {
        List<UUID> offerIds = vendorAcceptCommand.lines().stream()
                .map(VendorAcceptCommand.CommandLine::offerId)
                .toList();

        try {
            List<VendorAcceptance> acceptances = vendorService.acceptOnBehalfOfSellers(offerIds);

            log.info("All {} seller(s) accepted order {}", acceptances.size(), vendorAcceptCommand.orderNumber());

            vendorReplyPublisher.publishAccepted(
                    VendorAcceptedEvent.from(vendorAcceptCommand, acceptances));

        } catch (VendorRejectedException ex) {
            log.warn("Order {} rejected on offer {}: {}",
                    vendorAcceptCommand.orderNumber(), ex.getOfferId(), ex.getMessage());

            vendorReplyPublisher.publishRejected(
                    VendorRejectedEvent.from(vendorAcceptCommand, ex.getOfferId(), ex.getMessage()));
        }
    }

    @Override
    public void notifyCancellation(VendorReleaseCommand vendorReleaseCommand) {
        for (UUID offerId : vendorReleaseCommand.offerIds()) {
            vendorService.findSellerForOffer(offerId).ifPresentOrElse(
                    vendor -> log.info("Notifying seller {} that order {} was cancelled: {}",
                            vendor.code(), vendorReleaseCommand.orderNumber(), vendorReleaseCommand.reason()),
                    () -> log.warn("Cannot notify anyone for offer {} on cancelled order {}: "
                                    + "no seller is registered against it",
                            offerId, vendorReleaseCommand.orderNumber()));
        }
    }
}
