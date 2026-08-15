package com.ecommerce.inventory.entity;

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

/**
 * Stock held against a single offer. Kept out of {@link Product} because a product can be offered
 * by several sellers, each holding its own stock — the product row describes *what* is sold, this
 * row describes *how many* a given seller has.
 */
@Entity
@Table(
        name = "inventory",
        uniqueConstraints = @UniqueConstraint(name = "uk_inventory_offer_id", columnNames = "offer_id"),
        indexes = {
                @Index(name = "idx_inventory_product_id", columnList = "product_id"),
                @Index(name = "idx_inventory_offer_id", columnList = "offer_id")
        }
)
@Getter
@Setter
@NoArgsConstructor
public class Inventory {

    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    @Column(name = "id", nullable = false, updatable = false)
    private UUID id;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "product_id", nullable = false, updatable = false,
            foreignKey = @ForeignKey(name = "fk_inventory_product"))
    private Product product;

    /**
     * The seller's offer this stock belongs to. Owned by another service — stored as a bare UUID
     * with no FK, since that service's tables aren't in this database (database-per-service).
     */
    @Column(name = "offer_id", nullable = false, updatable = false)
    private UUID offerId;

    /** Never negative — enforced by the guarded conditional UPDATE in {@code InventoryRepository}. */
    @Column(name = "quantity", nullable = false)
    private int quantity;

    /** Drives the low-stock flag/report only; does not block any write. */
    @Column(name = "min_stock_quantity", nullable = false)
    private int minStockQuantity;

    @CreationTimestamp
    @Column(name = "created_at", nullable = false, updatable = false)
    private Instant createdAt;

    @UpdateTimestamp
    @Column(name = "updated_at", nullable = false)
    private Instant updatedAt;

    /**
     * Optimistic lock for ordinary entity saves. Stock mutations go through the guarded
     * conditional UPDATE instead, which bumps this same column directly in SQL so both mutation
     * paths stay consistent.
     */
    @Version
    @Column(name = "version", nullable = false)
    private Long version;
}
