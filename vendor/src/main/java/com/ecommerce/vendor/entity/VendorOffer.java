package com.ecommerce.vendor.entity;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.FetchType;
import jakarta.persistence.ForeignKey;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Index;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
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
        name = "vendor_offers",
        uniqueConstraints = @UniqueConstraint(name = "uk_vendor_offers_offer_id", columnNames = "offer_id"),
        indexes = {
                @Index(name = "idx_vendor_offers_vendor_id", columnList = "vendor_id"),
                @Index(name = "idx_vendor_offers_offer_id", columnList = "offer_id")
        }
)
@Getter
@Setter
@NoArgsConstructor
public class VendorOffer {

    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    @Column(name = "id", nullable = false, updatable = false)
    private UUID id;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "vendor_id", nullable = false, updatable = false,
            foreignKey = @ForeignKey(name = "fk_vendor_offers_vendor"))
    private Vendor vendor;

    @Column(name = "offer_id", nullable = false, updatable = false)
    private UUID offerId;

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
