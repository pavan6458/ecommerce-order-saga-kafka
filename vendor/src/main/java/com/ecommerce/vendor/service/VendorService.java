package com.ecommerce.vendor.service;

import com.ecommerce.vendor.domain.OfferListingRow;
import com.ecommerce.vendor.domain.VendorAcceptance;
import com.ecommerce.vendor.domain.VendorNotFoundException;
import com.ecommerce.vendor.domain.VendorOfferNotFoundException;
import com.ecommerce.vendor.domain.VendorRejectedException;
import com.ecommerce.vendor.dto.CreateVendorOfferRequest;
import com.ecommerce.vendor.dto.CreateVendorRequest;
import com.ecommerce.vendor.dto.UpdateVendorRequest;
import com.ecommerce.vendor.dto.VendorOfferResponse;
import com.ecommerce.vendor.dto.VendorResponse;
import com.ecommerce.vendor.entity.Vendor;
import com.ecommerce.vendor.entity.VendorOffer;
import com.ecommerce.vendor.repository.VendorOfferRepository;
import com.ecommerce.vendor.repository.VendorRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

@Service
public class VendorService {

    private final VendorRepository vendorRepository;
    private final VendorOfferRepository vendorOfferRepository;

    public VendorService(VendorRepository vendorRepository, VendorOfferRepository vendorOfferRepository) {
        this.vendorRepository = vendorRepository;
        this.vendorOfferRepository = vendorOfferRepository;
    }

    @Transactional
    public VendorResponse createVendor(CreateVendorRequest request) {
        Vendor vendor = new Vendor();
        vendor.setCode(request.code());
        vendor.setName(request.name());
        vendor.setEmail(request.email());
        vendor.setAutoAccept(request.autoAccept());
        vendor.setSlaMinutes(request.slaMinutes());
        vendor.setActive(true);

        return VendorResponse.from(vendorRepository.save(vendor));
    }

    @Transactional(readOnly = true)
    public VendorResponse getById(UUID id) {
        return VendorResponse.from(getEntryOrThrow(id));
    }

    @Transactional(readOnly = true)
    public VendorResponse getByCode(String code) {
        Vendor vendor = vendorRepository.findByCode(code)
                .orElseThrow(() -> new VendorNotFoundException("No vendor found for code: " + code));
        return VendorResponse.from(vendor);
    }

    @Transactional(readOnly = true)
    public List<VendorResponse> listVendors() {
        return vendorRepository.findAll().stream().map(VendorResponse::from).toList();
    }

    @Transactional
    public VendorResponse updateVendor(UUID id, UpdateVendorRequest request) {
        Vendor vendor = getEntryOrThrow(id);

        vendor.setName(request.name());
        vendor.setEmail(request.email());
        vendor.setAutoAccept(request.autoAccept());
        vendor.setSlaMinutes(request.slaMinutes());

        return VendorResponse.from(vendorRepository.save(vendor));
    }

    @Transactional
    public VendorResponse activate(UUID id) {
        Vendor vendor = getEntryOrThrow(id);
        vendor.setActive(true);
        return VendorResponse.from(vendorRepository.save(vendor));
    }

    @Transactional
    public VendorResponse deactivate(UUID id) {
        Vendor vendor = getEntryOrThrow(id);
        vendor.setActive(false);
        return VendorResponse.from(vendorRepository.save(vendor));
    }

    @Transactional
    public VendorOfferResponse registerOffer(CreateVendorOfferRequest request) {
        Vendor vendor = getEntryOrThrow(request.vendorId());

        VendorOffer offer = new VendorOffer();
        offer.setVendor(vendor);
        offer.setOfferId(request.offerId());

        return VendorOfferResponse.from(vendorOfferRepository.save(offer));
    }

    @Transactional(readOnly = true)
    public List<VendorOfferResponse> listOffers(UUID vendorId) {
        getEntryOrThrow(vendorId);
        return vendorOfferRepository.findByVendorId(vendorId).stream().map(VendorOfferResponse::from).toList();
    }

    @Transactional(readOnly = true)
    public VendorOfferResponse getOffer(UUID offerId) {
        VendorOffer offer = vendorOfferRepository.findByOfferId(offerId)
                .orElseThrow(() -> new VendorOfferNotFoundException(offerId));
        return VendorOfferResponse.from(offer);
    }

    @Transactional(readOnly = true)
    public List<VendorAcceptance> acceptOnBehalfOfSellers(List<UUID> offerIds) {
        List<VendorAcceptance> acceptances = new ArrayList<>(offerIds.size());

        for (UUID offerId : offerIds) {
            VendorOffer offer = vendorOfferRepository.findByOfferId(offerId)
                    .orElseThrow(() -> new VendorRejectedException(offerId,
                            "Offer %s is not registered to any seller".formatted(offerId)));

            Vendor vendor = offer.getVendor();

            if (!vendor.isActive()) {
                throw new VendorRejectedException(offerId,
                        "Seller %s is suspended and cannot accept orders".formatted(vendor.getCode()));
            }
            if (!vendor.isAutoAccept()) {
                throw new VendorRejectedException(offerId,
                        "Seller %s requires manual acceptance, which is not supported yet"
                                .formatted(vendor.getCode()));
            }

            acceptances.add(new VendorAcceptance(
                    offerId, vendor.getId(), vendor.getCode(), vendor.getSlaMinutes()));
        }

        return acceptances;
    }

    @Transactional
    public List<VendorOffer> registerListings(UUID vendorId, List<OfferListingRow> listings) {
        Vendor vendor = getEntryOrThrow(vendorId);

        List<VendorOffer> registered = new ArrayList<>(listings.size());
        for (OfferListingRow ignored : listings) {
            VendorOffer offer = new VendorOffer();
            offer.setVendor(vendor);
            offer.setOfferId(UUID.randomUUID());
            registered.add(vendorOfferRepository.save(offer));
        }

        return registered;
    }

    @Transactional(readOnly = true)
    public Optional<VendorResponse> findSellerForOffer(UUID offerId) {
        return vendorOfferRepository.findByOfferId(offerId)
                .map(offer -> VendorResponse.from(offer.getVendor()));
    }

    private Vendor getEntryOrThrow(UUID id) {
        return vendorRepository.findById(id).orElseThrow(() -> new VendorNotFoundException(id));
    }
}
