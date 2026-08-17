package com.ecommerce.orders.entity;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.Index;
import jakarta.persistence.Table;
import jakarta.persistence.UniqueConstraint;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import org.hibernate.annotations.UpdateTimestamp;

import java.math.BigDecimal;
import java.time.Instant;

@Entity
@Table(
        name = "catalogue_products",
        uniqueConstraints = @UniqueConstraint(name = "uk_catalogue_products_sku", columnNames = "sku"),
        indexes = @Index(name = "idx_catalogue_products_sku", columnList = "sku")
)
@Getter
@Setter
@NoArgsConstructor
public class CatalogueProduct {

    private static final int PRICE_SCALE = 2;

    @Id
    @Column(name = "product_id", nullable = false, updatable = false)
    private String productId;

    @Column(name = "sku", length = 50, nullable = false)
    private String sku;

    @Column(name = "name", length = 150, nullable = false)
    private String name;

    @Column(name = "price", nullable = false, precision = 12, scale = PRICE_SCALE)
    private BigDecimal price;

    @Column(name = "active", nullable = false)
    private boolean active;

    @UpdateTimestamp
    @Column(name = "updated_at", nullable = false)
    private Instant updatedAt;
}
