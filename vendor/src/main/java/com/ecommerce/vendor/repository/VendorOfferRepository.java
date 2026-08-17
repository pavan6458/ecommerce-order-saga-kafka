package com.ecommerce.vendor.repository;

import com.ecommerce.vendor.entity.VendorOffer;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

@Repository
public interface VendorOfferRepository extends JpaRepository<VendorOffer, UUID> {

    @EntityGraph(attributePaths = "vendor")
    Optional<VendorOffer> findByOfferId(UUID offerId);

    boolean existsByOfferId(UUID offerId);

    @EntityGraph(attributePaths = "vendor")
    List<VendorOffer> findByVendorId(UUID vendorId);
}
