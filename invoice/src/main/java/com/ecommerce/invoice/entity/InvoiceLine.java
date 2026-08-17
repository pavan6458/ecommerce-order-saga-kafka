package com.ecommerce.invoice.entity;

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
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.math.BigDecimal;
import java.util.UUID;

@Entity
@Table(
        name = "invoice_lines",
        indexes = @Index(name = "idx_invoice_lines_invoice_id", columnList = "invoice_id")
)
@Getter
@Setter
@NoArgsConstructor
public class InvoiceLine {

    private static final int AMOUNT_SCALE = 2;

    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    @Column(name = "id", nullable = false, updatable = false)
    private UUID id;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "invoice_id", nullable = false, updatable = false,
            foreignKey = @ForeignKey(name = "fk_invoice_lines_invoice"))
    private Invoice invoice;

    @Column(name = "product_id", nullable = false, updatable = false)
    private String productId;

    @Column(name = "description", length = 255, nullable = false, updatable = false)
    private String description;

    @Column(name = "quantity", nullable = false, updatable = false)
    private int quantity;

    @Column(name = "unit_price", nullable = false, precision = 12, scale = AMOUNT_SCALE, updatable = false)
    private BigDecimal unitPrice;

    @Column(name = "line_total", nullable = false, precision = 12, scale = AMOUNT_SCALE, updatable = false)
    private BigDecimal lineTotal;
}
