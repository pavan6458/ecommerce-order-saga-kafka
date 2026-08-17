package com.ecommerce.shipping.repository;

import com.ecommerce.shipping.domain.ShipmentStatus;
import com.ecommerce.shipping.entity.Shipment;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

@Repository
public interface ShipmentRepository extends JpaRepository<Shipment, UUID> {

    Optional<Shipment> findByOrderNumber(String orderNumber);

    Optional<Shipment> findByTrackingId(String trackingId);

    boolean existsByOrderNumber(String orderNumber);

    List<Shipment> findByStatus(ShipmentStatus status);
}
