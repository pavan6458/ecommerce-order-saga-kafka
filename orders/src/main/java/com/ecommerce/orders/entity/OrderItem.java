package com.ecommerce.orders.entity;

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
import lombok.AccessLevel;
import lombok.Getter;
import lombok.NoArgsConstructor;
import org.hibernate.annotations.CreationTimestamp;

import java.math.BigDecimal;
import java.time.Instant;
import java.util.UUID;

/**
 * A single line of an {@link Order}.
 *
 * <p>{@code productName} and {@code unitPrice} are snapshots taken when the order was placed —
 * later catalog or pricing changes must not rewrite what the customer agreed to. Instances are
 * created through {@link Order#addItem} so the parent's total stays in sync.
 */
@Entity
@Table(
        name = "order_items",
        indexes = {
                @Index(name = "idx_order_items_order_id", columnList = "order_id"),
                @Index(name = "idx_order_items_product_id", columnList = "product_id")
        }
)
@Getter
@NoArgsConstructor(access = AccessLevel.PROTECTED)
public class OrderItem {

    private static final int AMOUNT_SCALE = 2;

    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    @Column(name = "id", nullable = false, updatable = false)
    private UUID id;

    private String orderId;

    @Column(name = "product_id", nullable = false, updatable = false)
    private UUID productId;

    @Column(name = "product_name", length = 255, nullable = false, updatable = false)
    private String productName;

    @Column(name = "quantity", nullable = false)
    private int quantity;

    /** Snapshot of the price at purchase time. */
    @Column(name = "unit_price", nullable = false, precision = 12, scale = AMOUNT_SCALE, updatable = false)
    private BigDecimal unitPrice;

    /** {@code quantity × unitPrice}, materialized so reporting does not have to recompute it. */
    @Column(name = "total_price", nullable = false, precision = 12, scale = AMOUNT_SCALE)
    private BigDecimal totalPrice;

    @CreationTimestamp
    @Column(name = "created_at", nullable = false, updatable = false)
    private Instant createdAt;


}
