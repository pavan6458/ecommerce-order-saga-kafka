package com.ecommerce.shipping.entity;

import com.ecommerce.shipping.domain.ShipmentStatus;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Index;
import jakarta.persistence.Table;
import jakarta.persistence.UniqueConstraint;
import jakarta.persistence.Version;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import org.hibernate.annotations.CreationTimestamp;
import org.hibernate.annotations.UpdateTimestamp;

import java.time.Instant;
import java.util.UUID;

@Entity
@Table(
        name = "shipments",
        uniqueConstraints = @UniqueConstraint(name = "uk_shipments_order_number", columnNames = "order_number"),
        indexes = {
                @Index(name = "idx_shipments_order_id", columnList = "order_id"),
                @Index(name = "idx_shipments_saga_id", columnList = "saga_id"),
                @Index(name = "idx_shipments_tracking_id", columnList = "tracking_id"),
                @Index(name = "idx_shipments_status", columnList = "status")
        }
)
@Getter
@Setter
@NoArgsConstructor
public class Shipment {

    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    @Column(name = "id", nullable = false, updatable = false)
    private UUID id;

    @Column(name = "saga_id", nullable = false, updatable = false)
    private UUID sagaId;

    @Column(name = "order_id", nullable = false, updatable = false)
    private UUID orderId;

    @Column(name = "order_number", length = 50, nullable = false, updatable = false)
    private String orderNumber;

    @Column(name = "carrier", length = 50, nullable = false, updatable = false)
    private String carrier;

    @Column(name = "tracking_id", length = 50, nullable = false, updatable = false)
    private String trackingId;

    @Enumerated(EnumType.STRING)
    @Column(name = "status", length = ShipmentStatus.MAX_LENGTH, nullable = false)
    private ShipmentStatus status;

    @Column(name = "recipient_name", length = 150, nullable = false, updatable = false)
    private String recipientName;

    @Column(name = "destination_city", length = 100, nullable = false, updatable = false)
    private String destinationCity;

    @Column(name = "destination_postal_code", length = 20, nullable = false, updatable = false)
    private String destinationPostalCode;

    @Column(name = "destination_country_code", length = 2, nullable = false, updatable = false)
    private String destinationCountryCode;

    @Column(name = "cancelled_at")
    private Instant cancelledAt;

    @CreationTimestamp
    @Column(name = "created_at", nullable = false, updatable = false)
    private Instant createdAt;

    @UpdateTimestamp
    @Column(name = "updated_at", nullable = false)
    private Instant updatedAt;

    @Version
    @Column(name = "version", nullable = false)
    private Long version;
}
