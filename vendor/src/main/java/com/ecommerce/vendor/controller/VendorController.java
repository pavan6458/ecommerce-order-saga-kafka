package com.ecommerce.vendor.controller;

import com.ecommerce.vendor.dto.CreateVendorOfferRequest;
import com.ecommerce.vendor.dto.CreateVendorRequest;
import com.ecommerce.vendor.dto.OfferUploadResponse;
import com.ecommerce.vendor.dto.UpdateVendorRequest;
import com.ecommerce.vendor.dto.VendorOfferResponse;
import com.ecommerce.vendor.dto.VendorResponse;
import com.ecommerce.vendor.service.OfferOnboardingService;
import com.ecommerce.vendor.service.VendorService;
import jakarta.validation.Valid;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestPart;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.io.InputStream;
import java.net.URI;
import java.util.List;
import java.util.UUID;

@RestController
@RequestMapping("/api/v1/vendors")
public class VendorController {

    private final VendorService vendorService;
    private final OfferOnboardingService offerOnboardingService;

    public VendorController(VendorService vendorService, OfferOnboardingService offerOnboardingService) {
        this.vendorService = vendorService;
        this.offerOnboardingService = offerOnboardingService;
    }

    @PostMapping
    public ResponseEntity<VendorResponse> createVendor(@Valid @RequestBody CreateVendorRequest request) {
        VendorResponse vendor = vendorService.createVendor(request);
        return ResponseEntity.created(URI.create("/api/v1/vendors/" + vendor.id())).body(vendor);
    }

    @GetMapping
    public ResponseEntity<List<VendorResponse>> listVendors() {
        return ResponseEntity.ok(vendorService.listVendors());
    }

    @GetMapping("/{id}")
    public ResponseEntity<VendorResponse> getVendor(@PathVariable UUID id) {
        return ResponseEntity.ok(vendorService.getById(id));
    }

    @GetMapping("/by-code/{code}")
    public ResponseEntity<VendorResponse> getVendorByCode(@PathVariable String code) {
        return ResponseEntity.ok(vendorService.getByCode(code));
    }

    @PutMapping("/{id}")
    public ResponseEntity<VendorResponse> updateVendor(
            @PathVariable UUID id,
            @Valid @RequestBody UpdateVendorRequest request) {
        return ResponseEntity.ok(vendorService.updateVendor(id, request));
    }

    @PatchMapping("/{id}/activate")
    public ResponseEntity<VendorResponse> activate(@PathVariable UUID id) {
        return ResponseEntity.ok(vendorService.activate(id));
    }

    @PatchMapping("/{id}/deactivate")
    public ResponseEntity<VendorResponse> deactivate(@PathVariable UUID id) {
        return ResponseEntity.ok(vendorService.deactivate(id));
    }

    @PostMapping(value = "/{id}/offers/upload", consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
    public ResponseEntity<OfferUploadResponse> uploadOffers(
            @PathVariable UUID id,
            @RequestPart("file") MultipartFile file) throws IOException {

        if (file.isEmpty()) {
            throw new IllegalArgumentException("The uploaded file is empty");
        }

        try (InputStream xlsx = file.getInputStream()) {
            return ResponseEntity.accepted().body(offerOnboardingService.onboardFromSheet(id, xlsx));
        }
    }

    @PostMapping("/offers")
    public ResponseEntity<VendorOfferResponse> registerOffer(@Valid @RequestBody CreateVendorOfferRequest request) {
        VendorOfferResponse offer = vendorService.registerOffer(request);
        return ResponseEntity.created(URI.create("/api/v1/vendors/offers/" + offer.offerId())).body(offer);
    }

    @GetMapping("/offers/{offerId}")
    public ResponseEntity<VendorOfferResponse> getOffer(@PathVariable UUID offerId) {
        return ResponseEntity.ok(vendorService.getOffer(offerId));
    }

    @GetMapping("/{id}/offers")
    public ResponseEntity<List<VendorOfferResponse>> listOffers(@PathVariable UUID id) {
        return ResponseEntity.ok(vendorService.listOffers(id));
    }
}
